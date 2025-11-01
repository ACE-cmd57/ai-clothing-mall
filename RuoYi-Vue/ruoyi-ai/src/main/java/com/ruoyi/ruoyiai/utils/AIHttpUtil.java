package com.ruoyi.ruoyiai.utils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSONObject;

@Component
public class AIHttpUtil {
    @Value("${spring.ai.dashscope.api-key:}")
    private String apiKey;
    
    public String getApiKey() {
        return apiKey;
    }

    public String sendGet(String url) {
        BufferedReader in = null;
        StringBuilder result = new StringBuilder();
        try {
            URL realUrl = new URL(url);
            URLConnection conn = realUrl.openConnection();
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            in = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            String line;
            while ((line = in.readLine()) != null)
            {
                result.append(line);
            }
        }catch (Exception ex){
            ex.printStackTrace();
        }finally {
            try {
                if (in != null) {
                    in.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return result.toString();
    }

    public String sendPost(String url, String param) {
        PrintWriter out = null;
        BufferedReader in = null;
        StringBuilder result = new StringBuilder();
        try{
            URL realUrl = new URL(url);
            URLConnection conn = realUrl.openConnection();
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setRequestProperty("X-DashScope-Async","enable");
            conn.setDoOutput(true);
            conn.setDoInput(true);
            out = new PrintWriter(conn.getOutputStream());
            out.print(param);
            out.flush();
            in = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            String line;
            while ((line = in.readLine()) != null)
            {
                result.append(line);
            }
        }catch (Exception ex){
            ex.printStackTrace();
        }finally {
            try {
                if (out != null) {
                    out.close();
                }
                if (in != null) {
                    in.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return result.toString();
    }

    /**
     * 发送POST请求并支持流式响应（SSE格式）
     * @param url API地址
     * @param param 请求参数（JSON字符串）
     * @param chunkHandler 处理每个数据块的回调函数
     * @return 完整的响应内容
     */
    public String sendPostStream(String url, String param, Consumer<String> chunkHandler) {
        PrintWriter out = null;
        BufferedReader in = null;
        StringBuilder result = new StringBuilder();
        try {
            URL realUrl = new URL(url);
            HttpURLConnection conn = (HttpURLConnection) realUrl.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setRequestProperty("Accept", "text/event-stream"); // 支持SSE流式响应
            conn.setDoOutput(true);
            conn.setDoInput(true);
            conn.setChunkedStreamingMode(0); // 启用分块传输
            conn.setConnectTimeout(30000); // 连接超时30秒
            conn.setReadTimeout(300000); // 读取超时300秒（5分钟），支持长回答
            
            // 发送请求体
            out = new PrintWriter(conn.getOutputStream());
            out.print(param);
            out.flush();
            
            // 检查响应状态码
            int responseCode = conn.getResponseCode();
            if (responseCode != 200) {
                // 读取错误响应
                StringBuilder errorResponse = new StringBuilder();
                try (BufferedReader errorReader = new BufferedReader(
                    new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8))) {
                    String errorLine;
                    while ((errorLine = errorReader.readLine()) != null) {
                        errorResponse.append(errorLine);
                    }
                } catch (Exception e) {
                    // 忽略
                }
                
                String errorMsg = "API请求失败，状态码: " + responseCode + ", 响应: " + errorResponse.toString();
                throw new RuntimeException(errorMsg);
            }
            
            // 读取流式响应
            in = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            String line;
            
            while ((line = in.readLine()) != null) {
                result.append(line).append("\n");
                
                // 实时处理每一行SSE数据
                if (chunkHandler != null) {
                    String trimmedLine = line.trim();
                    // 兼容 "data:" 和 "data: " 两种格式
                    if (trimmedLine.startsWith("data:")) {
                        // 遇到data行，立即处理，包含完整的SSE格式
                        chunkHandler.accept(line + "\n\n");
                    }
                }
            }
            
        } catch (Exception ex) {
            // 如果出错，通知handler（如果有）
            if (chunkHandler != null) {
                try {
                    // 通过SSE格式发送错误信息
                    JSONObject errorObj = new JSONObject();
                    errorObj.put("error", true);
                    errorObj.put("message", "API调用失败: " + ex.getMessage());
                    errorObj.put("type", ex.getClass().getSimpleName());
                    chunkHandler.accept("data: " + errorObj.toJSONString() + "\n\n");
                } catch (Exception e) {
                    // 忽略
                }
            }
            
            // 重新抛出异常，让调用者知道出错了
            throw new RuntimeException("流式请求失败: " + ex.getMessage(), ex);
        } finally {
            try {
                if (out != null) {
                    out.close();
                }
                if (in != null) {
                    in.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return result.toString();
    }
}
