<template>
    <van-nav-bar title="伙伴匹配平台"/>
    <van-form @submit="onSubmit">
        <van-cell-group inset>
            <van-field
            v-model="userAccount"
            name="userAccount"
            label="账号"
            placeholder="请输入账号"
            :rules="[{ required: true, message: '请填写账号' }]"
            />
            <van-field
            v-model="userPassword"
            type="password"
            name="userPassword"
            label="密码"
            placeholder="请输入密码"
            :rules="[{ required: true, message: '请填写密码' }]"
            />
        </van-cell-group>
        <div style="margin: 16px; display: flex; gap: 10px;">
            <van-button round block type="primary" native-type="submit" style="flex: 1;">
                登录
            </van-button>
            <van-button round block type="primary" to="/register" style="flex: 1;">
                注册
            </van-button>
        </div>
    </van-form>
</template>

<script setup lang="ts">
    import { ref } from 'vue';
    import myAxios from '../plugings/myAxios';
    import { useRouter } from 'vue-router';
    const router = useRouter();

    const userAccount = ref('');
    const userPassword = ref('');
    const onSubmit = async () => {
        const res = await myAxios.post('/user/login', {
            userAccount: userAccount.value,
            userPassword: userPassword.value
        })
        if(res.code === 200){
            router.replace('/index');
        } else {
            console.error('登录失败:', res.data.message);
        }
    }
</script>

<style>

</style>