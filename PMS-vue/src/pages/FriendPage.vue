<template>
    <van-button type="round" @click="switchStatus()" id="btn">切换</van-button>
    <div>
        <van-button type="round" @click="doFriendAccept" id="btn">新的朋友</van-button>
        <div v-if="friendList.length>0">
            <van-card
                    v-for="friend in friendList"
                    :desc="friend.profit"
                    :title="friend.username"
                    :thumb="friend.avatarUrl"
                >
                <template  #footer>
                    <van-button size="small" type="primary" plain @click="openInvite(friend.id)">邀请入队</van-button>
                </template>
            </van-card>
        </div>
        <van-empty v-if="friendList.length<0 || !friendList" description="数据为空" />
    </div>
    <invite-team
      :show="showJoinPopup"
      :user-id="inviteTargetUserId"
      @update:show="val => showJoinPopup = val"
      @confirm="doInviteConfirm"
    />
</template>

<script setup lang="ts">
  import { ref,onMounted } from 'vue';
    import { useRoute,useRouter } from 'vue-router';
    import myAxios from '../plugings/myAxios';
    import InviteTeam from '../components/inviteTeam.vue';

    const route = useRoute();
    const router = useRouter();
    const friendList = ref([]);

    onMounted(async () => {
        const friendListData = await myAxios.get('/user/friends', {
        }).then((response) => {
            return response.data;
        }).catch((error) => {
            console.error('搜索出错:', error);
        });

        if(friendListData){
            friendList.value = friendListData;
        }
    });

    const switchStatus = () => {
        router.push('/team/join');
    };


    //邀请别人加入队伍
    const showJoinPopup = ref(false);
    const inviteTargetUserId = ref<number|string|null>(null);
    const openInvite = (userId:number|string) => {
        inviteTargetUserId.value = userId;
        showJoinPopup.value = true;
    };
    const doInviteConfirm = async ({ teamId, userId }:{ teamId:number, userId:number|string|null }) => {
        try {
            const res = await myAxios.post('/team/invite', { userId: userId,teamId: teamId });
            if(res.code === 200){
                console.log('邀请已发送');
            } else if(res.code === 20002){
                console.log('请勿重复邀请');
            }else if(res.code === 20003){
                console.log('超过最大人数');
            }  else {
                console.error('邀请失败:', res.message ?? '未知错误');
            }
        } catch (e:any) {
            console.error('邀请接口不可用或出错:', e);
        } finally {
            showJoinPopup.value = false;
        }
    };

    const doFriendAccept = () =>{
        router.push('/friend/accept');
    }
</script>

<style> 
    #btn{
        width: 100%; 
        background-color: #2E85E2; 
        color:white;
        border: none; 
        margin-bottom: 2px;
    }
</style>