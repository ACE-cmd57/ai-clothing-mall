package com.ruoyi.ruoyiai.controller;

// Spring AI 相关导入（需要 Spring Boot 3.x）
// import org.springframework.ai.chat.client.ChatClient;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.alibaba.fastjson.JSONObject;
import com.ruoyi.ruoyiai.entity.Cloth;
import com.ruoyi.ruoyiai.utils.AIHttpUtil;
import com.ruoyi.common.annotation.Anonymous;

import java.io.IOException;

/**
 * AI 聊天控制器
 * 
 * /chat 接口：使用阿里云通义千问API实现AI对话，支持流式响应（SSE）
 * /trycloth 接口：AI试衣功能
 * /getcloth 接口：获取AI试衣任务结果
 */
@RestController
@RequestMapping("/ai")
public class ChatController {
    @Autowired
    private AIHttpUtil httpUtil;

    // ChatClient 需要 Spring Boot 3.x，暂时注释
    // @Autowired(required = false)
    // private ChatClient chatClient;

    @RequestMapping(value =  "/hello")
    public String hello(){
        return "hello";
    }

    /**
     * AI 聊天接口（使用阿里云通义千问API）
     * 支持流式响应（Server-Sent Events）
     */
    @Anonymous
    @CrossOrigin(origins = {"http://localhost", "http://localhost:81", "http://127.0.0.1", "http://127.0.0.1:81"})
    @GetMapping(value = "/chat", produces = "text/event-stream;charset=UTF-8")
    public SseEmitter chat(@RequestParam("message") String message) {
        // 创建SSE发射器，超时时间30分钟
        SseEmitter emitter = new SseEmitter(1800000L);
        
        // 在后台线程中处理AI请求，避免阻塞
        new Thread(() -> {
            try {
                // 构建请求参数
                JSONObject params = new JSONObject();
                params.put("model", "qwen-turbo"); // 使用通义千问turbo模型
                
                // 构建消息数组
                java.util.List<JSONObject> messagesList = new java.util.ArrayList<>();
                
                // 系统提示词
                JSONObject systemMsg = new JSONObject();
                systemMsg.put("role", "system");
                systemMsg.put("content", "你是一个专业的服装时尚助手，名叫商城顾问。你可以帮助用户解答关于服装、时尚、购物、商品推荐、查看天气等问题。回答要简洁、专业、友好、要有感情");
                messagesList.add(systemMsg);
                
                // 用户消息
                JSONObject userMsg = new JSONObject();
                userMsg.put("role", "user");
                userMsg.put("content", message);
                messagesList.add(userMsg);
                
                JSONObject input = new JSONObject();
                input.put("messages", messagesList);
                params.put("input", input);
                
                // 启用流式输出
                JSONObject parameters = new JSONObject();
                parameters.put("incremental_output", true); // 启用增量输出
                params.put("parameters", parameters);
                
                // 调用阿里云通义千问流式API
                String apiUrl = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";
                
                // 标记是否已发送完成
                final boolean[] isCompleted = {false};
                
                // 使用Consumer接口处理流式响应
                final int[] dataCount = {0}; // 记录接收到的数据块数量
                final String[] accumulatedText = {""}; // 累积的完整文本
                final Object[] lock = {new Object()}; // 用于同步的锁对象
                final boolean[] streamFinished = {false}; // 标记流是否读取完成
                
                try {
                    // 检查API Key是否配置
                    if (httpUtil.getApiKey() == null || httpUtil.getApiKey().isEmpty()) {
                        emitter.send(SseEmitter.event().data("错误: API Key未配置，请在application.yml中配置spring.ai.dashscope.api-key"));
                        emitter.complete();
                        return;
                    }
                    
                    // 在后台线程中执行流式请求
                    new Thread(() -> {
                        try {
                            httpUtil.sendPostStream(apiUrl, params.toJSONString(), new java.util.function.Consumer<String>() {
                            @Override
                            public void accept(String chunk) {
                                if (isCompleted[0]) {
                                    return; // 已经完成，不再处理
                                }
                                
                                synchronized (lock[0]) {
                                    dataCount[0]++;
                                    
                                    // 解析SSE格式的数据
                                    if (chunk != null && !chunk.isEmpty()) {
                                        // 解析SSE格式: data: {...} 或 data:{...}（注意兼容无空格格式）
                                        String[] lines = chunk.split("\n");
                                        for (String line : lines) {
                                            String trimmedLine = line.trim();
                                            String jsonData = null;
                                            
                                            // 兼容 "data: " 和 "data:" 两种格式
                                            if (trimmedLine.startsWith("data: ")) {
                                                jsonData = trimmedLine.substring(6).trim();
                                            } else if (trimmedLine.startsWith("data:")) {
                                                jsonData = trimmedLine.substring(5).trim();
                                            }
                                            
                                            if (jsonData != null && !jsonData.isEmpty()) {
                                                if ("[DONE]".equals(jsonData)) {
                                                    if (!isCompleted[0]) {
                                                        isCompleted[0] = true;
                                                        try {
                                                            emitter.complete();
                                                        } catch (Exception e) {
                                                            e.printStackTrace();
                                                        }
                                                    }
                                                    return;
                                                }
                                                try {
                                                    JSONObject data = JSONObject.parseObject(jsonData);
                                                    JSONObject output = data.getJSONObject("output");
                                                    if (output != null) {
                                                        // 尝试多种数据格式
                                                        String content = null;
                                                        String finishReason = null;
                                                        
                                                        // 格式1: {"output":{"choices":[{"message":{"content":"..."}}]}}
                                                        com.alibaba.fastjson.JSONArray choices = output.getJSONArray("choices");
                                                        if (choices != null && !choices.isEmpty()) {
                                                            JSONObject choice = choices.getJSONObject(0);
                                                            JSONObject msg = choice.getJSONObject("message");
                                                            if (msg != null) {
                                                                content = msg.getString("content");
                                                            }
                                                            finishReason = choice.getString("finish_reason");
                                                        }
                                                        
                                                        // 格式2: {"output":{"text":"...", "finish_reason":"stop"}}（阿里云实际返回格式）
                                                        // 注意：当 incremental_output=true 时，API返回的text字段是累积的完整文本，不是增量文本
                                                        boolean isDelta = false; // 标记content是否来自delta字段
                                                        
                                                        if (content == null) {
                                                            // 优先检查delta字段（明确表示增量）
                                                            JSONObject delta = output.getJSONObject("delta");
                                                            if (delta != null) {
                                                                content = delta.getString("text");
                                                                if (content == null) {
                                                                    content = delta.getString("content");
                                                                }
                                                                // delta字段是增量，直接使用
                                                                if (content != null) {
                                                                    isDelta = true;
                                                                }
                                                            }
                                                            // 如果没有delta，使用text字段（这是累积文本）
                                                            if (content == null) {
                                                                content = output.getString("text");
                                                                if (content == null) {
                                                                    // 尝试直接从output获取content
                                                                    content = output.getString("content");
                                                                }
                                                            }
                                                        }
                                                        if (finishReason == null) {
                                                            finishReason = output.getString("finish_reason");
                                                        }
                                                        
                                                        // 处理文本内容
                                                        if (content != null && !content.isEmpty()) {
                                                            String incrementalContent = null;
                                                            
                                                            if (isDelta) {
                                                                // content来自delta字段，这是增量文本，直接使用
                                                                incrementalContent = content;
                                                                accumulatedText[0] += content;
                                                            } else {
                                                                // content来自text字段，这应该是累积文本
                                                                if (accumulatedText[0].isEmpty()) {
                                                                    // 首次收到内容，直接使用
                                                                    incrementalContent = content;
                                                                    accumulatedText[0] = content;
                                                                } else if (content.equals(accumulatedText[0])) {
                                                                    // 内容完全相同，说明没有新内容，跳过（避免重复）
                                                                    incrementalContent = null;
                                                                } else if (content.length() > accumulatedText[0].length() && 
                                                                           content.startsWith(accumulatedText[0])) {
                                                                    // 这是累积文本，提取增量部分
                                                                    incrementalContent = content.substring(accumulatedText[0].length());
                                                                    accumulatedText[0] = content; // 更新累积文本
                                                                } else if (content.length() < accumulatedText[0].length() && 
                                                                           accumulatedText[0].startsWith(content)) {
                                                                    // 当前内容比累积文本短，可能是中间状态，跳过
                                                                    incrementalContent = null;
                                                                } else {
                                                                    // 内容不同但不满足上述条件，可能是新的累积文本
                                                                    // 尝试提取增量（如果当前内容包含已累积的内容）
                                                                    if (content.startsWith(accumulatedText[0])) {
                                                                        incrementalContent = content.substring(accumulatedText[0].length());
                                                                        accumulatedText[0] = content;
                                                                    } else {
                                                                        // 无法判断，当作新的累积文本处理（只发送新增部分）
                                                                        // 这种情况应该很少见，但为了确保不丢失内容，我们发送完整内容
                                                                        // 但需要避免重复，所以只在累积文本为空或完全不同时发送
                                                                        incrementalContent = content;
                                                                        accumulatedText[0] = content;
                                                                    }
                                                                }
                                                            }
                                                            
                                                            // 发送增量内容给前端（只发送一次）
                                                            if (incrementalContent != null && !incrementalContent.isEmpty()) {
                                                                try {
                                                                    emitter.send(SseEmitter.event().data(incrementalContent));
                                                                } catch (IOException e) {
                                                                    if (!isCompleted[0]) {
                                                                        isCompleted[0] = true;
                                                                        try {
                                                                            emitter.completeWithError(e);
                                                                        } catch (Exception ex) {
                                                                            // 忽略
                                                                        }
                                                                    }
                                                                    return;
                                                                }
                                                            }
                                                        }
                                                        
                                                        // 检查是否完成（只有在 finishReason 明确为 stop 或 end_turn 时才完成）
                                                        if (finishReason != null && ("stop".equals(finishReason) || "end_turn".equals(finishReason))) {
                                                            if (!isCompleted[0]) {
                                                                isCompleted[0] = true;
                                                                try {
                                                                    emitter.complete();
                                                                } catch (Exception e) {
                                                                    // 忽略
                                                                }
                                                            }
                                                            return;
                                                        }
                                                    }
                                                } catch (Exception e) {
                                                    // 检查是否是错误响应
                                                    try {
                                                        JSONObject errorData = JSONObject.parseObject(jsonData);
                                                        if (errorData.containsKey("error") && errorData.getBoolean("error")) {
                                                            String errorMsg = errorData.getString("message");
                                                            // 通过SSE发送错误信息给前端
                                                            try {
                                                                emitter.send(SseEmitter.event().data("错误: " + errorMsg));
                                                            } catch (IOException ioEx) {
                                                                // 忽略
                                                            }
                                                            return;
                                                        }
                                                    } catch (Exception ex) {
                                                        // 不是JSON格式的错误响应，继续原来的处理
                                                    }
                                                    // 忽略解析错误，继续处理下一行
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            });
                            
                            // 标记流读取完成
                            synchronized (lock[0]) {
                                streamFinished[0] = true;
                                lock[0].notifyAll();
                            }
                        } catch (RuntimeException e) {
                            synchronized (lock[0]) {
                                streamFinished[0] = true;
                                lock[0].notifyAll();
                            }
                            if (!isCompleted[0]) {
                                // 如果API调用失败，发送错误信息
                                String errorMsg = e.getMessage();
                                
                                // 检查是否是常见的错误类型
                                String userFriendlyMsg = errorMsg;
                                if (errorMsg != null) {
                                    if (errorMsg.contains("401") || errorMsg.contains("Unauthorized")) {
                                        userFriendlyMsg = "API Key无效，请检查配置";
                                    } else if (errorMsg.contains("403") || errorMsg.contains("Forbidden")) {
                                        userFriendlyMsg = "API访问被拒绝，请检查权限";
                                    } else if (errorMsg.contains("timeout") || errorMsg.contains("超时")) {
                                        userFriendlyMsg = "请求超时，请检查网络连接";
                                    } else if (errorMsg.contains("Connection") || errorMsg.contains("连接")) {
                                        userFriendlyMsg = "网络连接失败，请检查网络";
                                    } else if (errorMsg.contains("500") || errorMsg.contains("Internal Server Error")) {
                                        userFriendlyMsg = "服务器内部错误，请稍后重试";
                                    }
                                }
                                
                                try {
                                    emitter.send(SseEmitter.event().data("错误: " + userFriendlyMsg));
                                    isCompleted[0] = true;
                                    emitter.complete();
                                } catch (IOException ioEx) {
                                    try {
                                        emitter.completeWithError(e);
                                    } catch (Exception ex) {
                                        // 忽略
                                    }
                                }
                            }
                        }
                    }).start();
                    
                    // 等待流式数据读取完成，并给足够的时间处理所有数据块
                    synchronized (lock[0]) {
                        while (!streamFinished[0] && !isCompleted[0]) {
                            try {
                                lock[0].wait(100); // 每100ms检查一次
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                break;
                            }
                        }
                        
                        // 流读取完成后，等待额外的时间确保所有数据块都已处理
                        if (streamFinished[0] && !isCompleted[0]) {
                            // 等待最多5秒，让所有数据块有时间处理完成
                            for (int i = 0; i < 50 && !isCompleted[0]; i++) {
                                try {
                                    lock[0].wait(100);
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                    break;
                                }
                            }
                            
                            // 如果仍然没有完成，且没有收到任何数据，发送错误信息
                            if (!isCompleted[0]) {
                                if (dataCount[0] == 0) {
                                    try {
                                        emitter.send(SseEmitter.event().data("错误: 未收到AI响应数据，请检查API配置和网络连接"));
                                    } catch (IOException e) {
                                        // 忽略
                                    }
                                }
                                // 强制完成连接（如果还没有完成的话）
                                try {
                                    isCompleted[0] = true;
                                    emitter.complete();
                                } catch (Exception e) {
                                    // 忽略
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    if (!isCompleted[0]) {
                        try {
                            emitter.completeWithError(e);
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                try {
                    emitter.completeWithError(e);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }).start();
        
        // 设置超时和完成回调
        emitter.onTimeout(() -> {
            try {
                emitter.complete();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        
        emitter.onError((ex) -> {
            ex.printStackTrace();
        });
        
        return emitter;
    }

    // POST请求，处理TryCloth
    @Anonymous
    @CrossOrigin(origins = {"http://localhost", "http://localhost:80", "http://127.0.0.1", "http://127.0.0.1:80"})
    @PostMapping (value = "/trycloth")
    @ResponseBody
    public JSONObject trycloth(@RequestBody Cloth cloth){
        JSONObject repsonseObject = new JSONObject();
        try {
            JSONObject params = new JSONObject();
            params.put("model","aitryon");
            JSONObject input = new JSONObject();
            input.put("top_garment_url",cloth.getTop_garment_url());
            input.put("bottom_garment_url",cloth.getBottom_garment_url());
            input.put("person_image_url",cloth.getPerson_image_url());
            params.put("input",input);
            JSONObject parameters = new JSONObject();
            parameters.put("resolution",-1);
            parameters.put("restore_face",true);
            params.put("parameters",parameters);
            String result = httpUtil.sendPost("https://dashscope.aliyuncs.com/api/v1/services/aigc/image2image/image-synthesis",params.toJSONString());
            JSONObject resultJson = JSONObject.parseObject(result);
            if (resultJson == null) {
                repsonseObject.put("code",500);
                repsonseObject.put("message","接口调用失败：响应解析失败");
                repsonseObject.put("data","");
                return repsonseObject;
            }
            JSONObject output = resultJson.getJSONObject("output");
            if (output == null) {
                repsonseObject.put("code",500);
                repsonseObject.put("message","接口调用失败：响应格式错误");
                repsonseObject.put("data","");
                return repsonseObject;
            }
            String taskId = output.getString("task_id");
            if (taskId == null || taskId.isEmpty()) {
                repsonseObject.put("code",500);
                repsonseObject.put("message","接口调用失败：未获取到任务ID");
                repsonseObject.put("data","");
                return repsonseObject;
            }
            repsonseObject.put("code",200);
            repsonseObject.put("message","接口调用成功");
            repsonseObject.put("data",taskId);
        }catch (Exception ex){
            ex.printStackTrace();
            repsonseObject.put("code",500);
            repsonseObject.put("message","接口调用失败");
            repsonseObject.put("data","");
        }
        return repsonseObject;
    }

    @Anonymous
    @CrossOrigin(origins = {"http://localhost", "http://localhost:80", "http://127.0.0.1", "http://127.0.0.1:80"})
    @GetMapping(value = "/getcloth")
    @ResponseBody
    public JSONObject getcloth(@RequestParam("taskId") String taskId){
        JSONObject repsonseObject = new JSONObject();
        try{
            String result = httpUtil.sendGet("https://dashscope.aliyuncs.com/api/v1/tasks/" + taskId);
            JSONObject resultJson = JSONObject.parseObject(result);
            if (resultJson == null) {
                repsonseObject.put("code",500);
                repsonseObject.put("message","任务信息获取失败：响应解析失败");
                repsonseObject.put("data","");
                return repsonseObject;
            }
            JSONObject output = resultJson.getJSONObject("output");
            
            if(output == null){
                repsonseObject.put("code",500);
                repsonseObject.put("message","任务信息获取失败：响应格式错误");
                repsonseObject.put("data","");
                return repsonseObject;
            }
            
            String taskStatus = output.getString("task_status");
            if("SUCCEEDED".equals(taskStatus)){
                repsonseObject.put("code",200);
                repsonseObject.put("message","接口调用成功");
                repsonseObject.put("data",output.getString("image_url"));
            } else if("PENDING".equals(taskStatus) || "RUNNING".equals(taskStatus)){
                // 任务还在处理中
                repsonseObject.put("code",202);
                repsonseObject.put("message","任务处理中，请稍候");
                repsonseObject.put("data","");
            } else if("FAILED".equals(taskStatus)){
                // 任务失败
                repsonseObject.put("code",500);
                repsonseObject.put("message","任务处理失败");
                repsonseObject.put("data","");
            } else {
                // 其他未知状态
                repsonseObject.put("code",202);
                repsonseObject.put("message","任务状态: " + taskStatus);
                repsonseObject.put("data","");
            }
        }catch (Exception ex){
            ex.printStackTrace();
            repsonseObject.put("code",500);
            repsonseObject.put("message",ex.getMessage());
            repsonseObject.put("data","");
        }
        return repsonseObject;
    }
}
