<template>
    <van-nav-bar
      title="伙伴匹配平台"
      left-arrow
      @click-left="onClickLeft"
      @click-right="onClickRight"
      fixed
      placeholder
      v-if="!['/','/register'].includes($route.path)"
    >
      <template v-if="indexName === 'index' || indexName === 'team'" #right>
        <van-icon name="search" size="18" />
      </template>
    </van-nav-bar>
    <div id="content" :style="{ paddingBottom: ['/','/register','/chat'].includes($route.path) ? '0' : '50px' }">
      <router-view />
    </div>
    <van-tabbar route @change="onChange" v-if="!['/','/register','/chat'].includes($route.path)">
      <van-tabbar-item to="/index" icon="home-o" name="index">主页</van-tabbar-item>
      <van-tabbar-item to="/team" icon="search" name="team">队伍</van-tabbar-item>
      <van-tabbar-item to="/friend" icon="friends-o" :badge="friendNum > 0 ? friendNum : undefined">好友</van-tabbar-item>
      <van-tabbar-item to="/user" icon="friends-o" name="user">个人</van-tabbar-item>
    </van-tabbar>
</template>

<script setup lang="ts">
    import { useRouter } from 'vue-router';
    import { ref , watch , onMounted } from 'vue';
    import InviteTeam from '../components/inviteTeam.vue';
    import myAxios from '../plugings/myAxios';

    const router = useRouter();
    const indexName = ref('index');
    //好友提示数字
    const friendNum = ref(0);

    const onClickLeft = (index) => {
      router.back();
    };
    const onClickRight = (index) => {
      router.push({
        path:'/search',
        query:{path:indexName.value}
      });
    };

    const onChange = (index) => {
      indexName.value = index;
    };

    const getFriendNum = async () =>{
      const res = await myAxios.get('/friend/num');
      if(res.code === 200){
        friendNum.value = res.data;
      }else{
        console.log("后端传入失败");
      }
    }

    watch(
      () => router.currentRoute.value.path,
      (path) => {
        indexName.value = path.replace(/^\//, '');
        getFriendNum();
      }
    );

    onMounted( async () =>{
      getFriendNum();
    });
</script>

<style>
  
</style>