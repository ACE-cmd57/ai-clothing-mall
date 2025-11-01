<template>
 
   <div style="display: flex; flex-direction: column;width: 100%; align-items: center;">
      <div class="cloth">

          <div style="width: 300px;display: flex; flex-direction: column;">
                <div><h2>上衣</h2></div>
                <select v-model="top_garment_url" width="300px">
                    <option v-for="item in top_garment_urls" :value="item" :key="item">
                        {{item}}
                    </option>
                </select>
                <img :src="top_garment_url" width="300px"/>
          </div>
          <div style="width: 300px;display: flex; flex-direction: column;">
                <div><h2>下装</h2></div>
                <select v-model="bottom_garment_url" width="300px">
                    <option v-for="item in bottom_garment_urls" :value="item" :key="item">
                        {{item}}
                    </option>
                </select>
                <img :src="bottom_garment_url" width="300px"/>
          </div>
            <div style="width: 300px; margin-left: 20px;display: flex; flex-direction: column;">
                <div><h2>模特</h2></div>
                <select v-model="person_image_url" width="300px">
                    <option v-for="item in person_image_urls" :value="item" :key="item">
                        {{item}}
                    </option>
                </select>
                <img :src="person_image_url" width="300px"/>
            </div>
          <div style="width: 300px; margin-left: 20px;display: flex; flex-direction: column;">
                <div><h2>穿衣效果图</h2></div>
                <img :src="image_url" width="300px"/>
          </div>
      </div>
      <div>
          <button 
                class="send-button" 
                @click="tryCloth">AI穿衣</button>
      </div>
      <div class="hello">
        <div style="text-align:left;width:100%;">{{ currentMessages }}</div>
        <div style="margin-top: 20px; margin-bottom: 20px;">
           <textarea
            v-model="userInput"
                  @keydown.enter.prevent="sendMessage"
                  :placeholder="getPlaceholder()"
                  rows="5"
                  ref="inputRef"
                  cols="100"
          ></textarea>
          </div>
          <button 
                class="send-button" 
                @click="sendMessage"
                :disabled="!userInput.trim()"
          >发送</button>
      </div>
  </div>

  
</template>

<script>
import { chatAPI } from '../services/api'


export default {
  name: 'HelloWorld',
  data() {
    return {
       currentMessages : '',
       userInput: '',
       taskId:'',
       image_url:'',
       intervalId : undefined,
       taskNum : undefined,
       top_garment_url : 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/03.jpg',
       bottom_garment_url:'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/06.jpg',
       person_image_url : 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/02.png',

       top_garment_urls :['https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/03.jpg',
                         'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/04.png',
                         'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/02.jpg',
                         'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/05.webp'],

       bottom_garment_urls:['https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/06.jpg',
                         'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/07.webp',
                         'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/08.jpg',
                         'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/09.jpg'],
       
       person_image_urls:['https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/02.png',
                           'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/01.png',
                           'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/03.png']                 
    }
  },
  beforeUnmount(){
      clearInterval(this.intervalId)
  },
  methods:{
    getPlaceholder(){
      return '输入消息，可上传图片、音频或视频...'
    },
    async sendMessage(){

      const message = this.userInput.trim()

      if(!message) return

      this.userInput = ''

      const reader = await chatAPI.sendMessage(message)
      const decoder = new TextDecoder('utf-8')
      let accumulatedContent = '' 
      let flag = true
      while(flag){
        const { done, value } = await reader.read()
        if(done){
           flag = false
           break
        }
        accumulatedContent += decoder.decode(value)
        this.currentMessages = accumulatedContent

      }

   
     
    },
    tryCloth(){
        var cloth = {
             top_garment_url :  this.top_garment_url,
             bottom_garment_url : this.bottom_garment_url,
             person_image_url : this.person_image_url
        }
        chatAPI.trycloth(cloth).then(res=>{
            return res.json();
        }).then(res=>{ 
           console.log(res);
           if(res.code === 200){
                console.log('Task ID:', res.data);
                this.taskId = res.data;
                this.taskNum = 0;
                // 增加轮询次数到20次（最多100秒），因为AI任务可能需要更长时间
                this.intervalId = setInterval(()=>{
                    this.taskNum += 1;
                    if(this.taskNum > 20){
                        clearInterval(this.intervalId);
                        console.log('轮询超时');
                    }else{
                        this.getCloth()
                    }
                },5000)
            }else{
                console.error('创建任务失败:', res.message);
            }
        }).catch(err => {
            console.error('请求失败:', err);
        })
    },
    getCloth(){
        chatAPI.getcloth(this.taskId).then(res=>{
           return res.json();
        }).then((res)=>{
            console.log('任务状态查询结果:', res);
            if(!res || !res.code){
                console.error('响应格式错误:', res);
                return;
            }
            if(res.code === 200){
                // 任务成功完成
                this.image_url = res.data;
                clearInterval(this.intervalId);
                console.log('图片URL:', res.data);
            } else if(res.code === 202){
                // 任务还在处理中，继续等待
                console.log(res.message || '任务处理中，请稍候...');
            } else if(res.code === 500){
                // 任务失败，停止轮询
                clearInterval(this.intervalId);
                console.error('任务失败:', res.message);
            } else {
                // 其他情况
                console.log('任务状态:', res.message || '未知状态');
            }
        }).catch(err => {
            console.error('查询任务状态失败:', err);
        })
    }
  }
}


</script>


<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped>
   .send-button {
          width: 200px;
          padding: 5px;
          border: none;
          border-radius: 0.75rem;
          background: #007CF0;
          color: white;
          cursor: pointer;
          transition: all 0.2s ease;
   }

   .cloth{
       width: 100%;
       display: flex;
       flex-direction: row;
       justify-content: center;
   }
          


 
</style>
