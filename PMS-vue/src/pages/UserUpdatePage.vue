<template>
    <template v-if="user">
        <van-cell title="账号"  :value="user.userAccount" />
        <van-cell title="用户名" is-link to="/user/edit" :value="user.username" @click="toEdit('username','用户名', user.username)"/>
        <van-cell title="头像" is-link @click="toEditAvatar">
            <img style="height: 48px" :src="user.avatarUrl" />
        </van-cell>
        <van-cell title="密码" is-link to="/user/edit" @click="toEdit('password','密码', user.id)"/>
        <van-cell title="性别" is-link on :value="analysisSex(user.gender)" @click="toEdit('gender','性别', user.gender)"/>
        <van-cell title="电话" is-link to="/user/edit" :value="user.phone" @click="toEdit('phone','电话', user.phone)"/>
        <van-cell title="邮箱" is-link to="/user/edit" :value="user.email" @click="toEdit('email','邮箱', user.email)"/>
        <van-cell title="标签" is-link to="/user/edit/tags" @click="toEditTags(user.tags,user.id)">
            <van-tag plain type="danger" v-for="tag in JSON.parse(user.tags)" style="margin-right: 8px; margin-top: 8px;">
                    {{ tag }}
            </van-tag>
        </van-cell>
        <van-cell title="注册时间"  :value="formatDate(user.createTime)" />
    </template>
</template>

<script setup lang="ts">
    import { ref ,onMounted } from 'vue';
    import { useRouter } from 'vue-router';
    import myAxios from '../plugings/myAxios';

    const router = useRouter();
    const user = ref();

    onMounted(
        async () => {
            const res = await myAxios.get('/user/current');
            if(res.code === 200){
                user.value = res.data;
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

    const toEditAvatar = () => {
        router.push('/user/edit/avatar');
    }

    const toEditTags = (tags: string[],id: number) =>{
        router.push({
            path:'/user/edit/tags',
            query: {
                id: id,
                tags: tags
            }
        });
    }

    const analysisSex = (index) =>{
        const v = Number(index);
        if (v === 0) return '女';
        if (v === 1) return '男';
        return '无';
    }

    //规范日期格式
    const formatDate = (d: string | number | Date) => {
        const date = new Date(d);
        if (isNaN(date.getTime())) return String(d ?? '');
        const y = date.getFullYear();
        const m = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        const h = String(date.getHours()).padStart(2, '0');
        const min = String(date.getMinutes()).padStart(2, '0');
        const s = String(date.getSeconds()).padStart(2, '0');
        return `${y}-${m}-${day} ${h}:${min}:${s}`;
    }

</script>

<style>

</style>
