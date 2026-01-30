<template>
     <div v-if="inviteFriendList.length>0">
        <van-card
          v-for="friend in inviteFriendList"
          :desc="friend.profit"
          :title="friend.username"
          :thumb="friend.avatarUrl"
        >
          <template #footer>
            <van-button size="small" type="primary" plain @click="agreeFriend(friend.id)">同意</van-button>
            <van-button size="small" type="primary" plain @click="rejectFriend(friend.id)">拒绝</van-button>
          </template>
        </van-card>
      </div>
      <van-empty v-if="inviteFriendList.length<0 || !inviteFriendList" description="数据为空" />
</template>

<script setup lang="ts">
  import { ref,onMounted } from 'vue';
  import { useRoute,useRouter } from 'vue-router';
  import myAxios from '../plugings/myAxios';

  const route = useRoute();
  const router = useRouter();
  //邀请的好友
  const inviteFriendList = ref([]);
  //获取自己的信息
  const currentUser = ref();
  const getCurrentUser = async () => {
    const res = await myAxios.get('/user/current');
    if(res.code === 200){
      currentUser.value = res.data;
    } else {
      console.error('获取用户信息失败:', res.message);
    }              
  };

  onMounted(async () => {
    const friendListData = await myAxios.get('/user/friends/invite', {
    }).then((response) => {
        return response.data;
    }).catch((error) => {
        console.error('搜索出错:', error);
    });

    if(friendListData){
      inviteFriendList.value = friendListData;
    }
    getCurrentUser();   
  });

  //同意按钮
  const agreeFriend = async (friendId:number) =>{
    const res = await myAxios.post('/friend/accept', {
      userId:currentUser.value.id,
      friendId:friendId,
      friendStatus:1
    });
    if(res.code === 200){
      inviteFriendList.value = inviteFriendList.value.filter((friend) => friend.id !== friendId);
    }else{
      console.error('同意失败:', res.message);
    }  
  }
    
  //拒绝按钮
  const rejectFriend = async (friendId:number) =>{
      const res = await myAxios.post('/friend/accept', {
      userId:currentUser.value.id,
      friendId:friendId,
      friendStatus:2
    });
    if(res.code === 200){
      inviteFriendList.value = inviteFriendList.value.filter((friend) => friend.id !== friendId);
    }else{
      console.error('拒绝失败:', res.message);
    }  
  }

</script>

<style>
  
</style>