<template>
    <template v-if="user">
        <van-cell title="修改信息" is-link to="/user/update" />
        <van-cell title="我创建的队伍" is-link to="/user/team/create" />
        <van-cell v-if="isAdminFlag" title="修改标签" is-link to="/tags/update" />
        <van-cell v-if="isAdminFlag" title="数据分析" is-link to="/data/analysis" />
        <van-button type="primary" style="width: 100%;" @click="logout()">退出</van-button>
    </template>
</template>

<script setup lang="ts">
    import { ref ,onMounted } from 'vue';
    import { useRouter } from 'vue-router';
    import myAxios from '../plugings/myAxios';

    const router = useRouter();
    const user = ref();
    const isAdminFlag = ref(false);

    onMounted(
        async () => {
            const res = await myAxios.get('/user/current');
            if(res.code === 200){
                user.value = res.data;
                isAdmin();
            } else {
                router.replace('/user/login');
            }
        }
    )

    const toEdit = (editKey:string,editName:string,currentValue:string) => {
        router.push({
            path:'/user/edit',
            query: {
                editKey,
                editName,
                currentValue
            }
        });
    }

    const logout = async () => {
        const res = await myAxios.post('/user/logout');
        if(res.code === 200){
            router.replace('/');
        } else {
            console.error('退出失败:', res.message);
        }
    }

    const isAdmin = async () => {
        const res = await myAxios.get('/user/admin');
        if(res.code === 200){
            isAdminFlag.value = res.data;
        }
    }
</script>

<style>

</style>