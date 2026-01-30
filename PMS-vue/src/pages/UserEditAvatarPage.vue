<template>
  <div class="avatar-upload-container">
    <template v-if="!showCropper">
      <div class="upload-section">
        <van-uploader
          v-model="fileList"
          :max-count="1"
          :after-read="afterRead"
          accept="image/*"
        >
          <div class="upload-button">
            <van-icon name="photograph" size="48" color="#1989fa" />
            <p>点击选择头像</p>
          </div>
        </van-uploader>
      </div>
    </template>
    
    <template v-else>
      <div class="cropper-section">
        <div class="cropper-container">
          <img ref="image" :src="croppedImage" alt="裁剪预览" />
        </div>
        <div class="cropper-actions">
          <van-button round block type="default" @click="cancelCrop">
            重新选择
          </van-button>
          <van-button round block type="primary" @click="confirmCrop" :loading="loading">
            {{ loading ? '上传中...' : '确认上传' }}
          </van-button>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
    import { ref } from 'vue';
    import { useRouter } from 'vue-router';
    import myAxios from '../plugings/myAxios';

    const router = useRouter();
    const fileList = ref([]);
    const loading = ref(false);
    const showCropper = ref(false);
    const imageSrc = ref('');
    const image = ref();
    const croppedImage = ref('');

    const afterRead = (file) => {
        const reader = new FileReader();
        reader.onload = (e) => {
            imageSrc.value = e.target.result as string;
            showCropper.value = true;
            // 自动裁剪图片
            setTimeout(autoCrop, 100);
        };
        reader.readAsDataURL(file.file);
    }

    const autoCrop = () => {
        const img = new Image();
        img.onload = () => {
            const canvas = document.createElement('canvas');
            const ctx = canvas.getContext('2d');
            
            // 设置 canvas 尺寸
            canvas.width = 300;
            canvas.height = 300;
            
            // 计算缩放比例
            const scale = 300 / Math.min(img.width, img.height);
            const scaledWidth = img.width * scale;
            const scaledHeight = img.height * scale;
            
            // 计算居中裁剪位置
            const offsetX = (scaledWidth - 300) / 2;
            const offsetY = (scaledHeight - 300) / 2;
            
            // 绘制并裁剪图片
            ctx.drawImage(
                img, 
                0, 0, img.width, img.height, // 源区域
                -offsetX, -offsetY, scaledWidth, scaledHeight // 目标区域（居中裁剪）
            );
            
            // 转换为 data URL
            croppedImage.value = canvas.toDataURL('image/jpeg', 0.9);
        };
        img.src = imageSrc.value;
    }

    const cancelCrop = () => {
        showCropper.value = false;
        fileList.value = [];
        imageSrc.value = '';
        croppedImage.value = '';
    }

    const confirmCrop = async () => {
        if (croppedImage.value) {
            loading.value = true;
            try {
                const blob = await fetch(croppedImage.value).then(r => r.blob());
                const formData = new FormData();
                formData.append('file', blob, 'avatar.jpg');

                const res = await myAxios.post('user/avatar/upload', formData, {
                    headers: {
                        'Content-Type': 'multipart/form-data'
                    }
                });

                if (res.code === 200) {
                    router.back();
                }
            } catch (error) {
                console.error('上传失败:', error);
            } finally {
                loading.value = false;
            }
        }
    }
</script>

<style scoped>
.avatar-upload-container {
    min-height: 100vh;
    background: #f7f8fa;
    padding: 20px;
}

.upload-section {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 60vh;
}

.upload-button {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    width: 200px;
    height: 200px;
    border: 2px dashed #1989fa;
    border-radius: 8px;
    background: #fff;
    cursor: pointer;
    transition: all 0.3s;
}

.upload-button:hover {
    border-color: #0066cc;
    background: #f0f8ff;
}

.upload-button p {
    margin: 12px 0 0 0;
    color: #1989fa;
    font-size: 14px;
}

.cropper-section {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.cropper-container {
    width: 100%;
    height: 400px;
    margin-bottom: 20px;
    overflow: hidden;
}

.cropper-container img {
    max-width: 100%;
    display: block;
}

.cropper-actions {
    display: flex;
    gap: 12px;
}

.preview-section {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    margin-top: 20px;
}

.preview-title {
    margin: 0 0 16px 0;
    font-size: 16px;
    font-weight: 500;
    color: #323233;
    text-align: center;
}

.preview-image {
    display: flex;
    justify-content: center;
    margin-bottom: 20px;
}

.preview-image img {
    width: 200px;
    height: 200px;
    border-radius: 8px;
    border: 2px solid #1989fa;
    object-fit: cover;
}

.upload-actions {
    margin-top: 16px;
}
</style>