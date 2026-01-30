<template>
  <van-card
        v-for="team in visibleTeams"
        :thumb="teamPng"
        :desc="team.description"
        :title="`${team.name}`"
    >
        <template #tags>
            <van-tag plain type="danger" style="margin-right: 8px; margin-top: 8px;">
                {{ teamStatusEnum[team.status] }}
            </van-tag>
            <van-tag plain type="primary" v-for="tag in normalizeTags(team.tags)" style="margin-right: 8px; margin-top: 8px;">
                {{ tag }}
            </van-tag>
        </template>
        <template #bottom>
            <div>
                {{ '最大人数:'+team.maxNum }}
            </div>
            <div v-if="team.expireTime">
                {{ '过期时间:'+formatDate(team.expireTime) }}
            </div>
            <div>
                {{ '创造时间:'+formatDate(team.createTime) }}
            </div>
        </template>
        <template #footer>
            <van-button v-if="team.userId === currentUser?.id" size="small" type="primary" plain @click="doUpdateTeam(team.id)">更新队伍</van-button>
            <van-button v-if="team.userId === currentUser?.id" size="small" type="primary" plain @click="openKickPopup(team.id)">踢人</van-button>
            <van-button v-if="!JoiningTeam(team.id)" size="small" type="primary" plain @click="openJoin(team)">加入队伍</van-button>
            <van-button v-if="JoiningTeam(team.id)" size="small" type="primary" plain @click="doQuit(team.id)">退出队伍</van-button>
            <van-button v-if="team.userId === currentUser?.id" size="small" type="primary" plain @click="doDeleteTeam(team.id)">解散队伍</van-button>
        </template>
    </van-card>
    <van-popup v-model:show="showPwdPopup" position="center" round>
      <div class="pwd-popup">
        <van-field v-model="passwordInput" type="password" placeholder="请输入队伍密码" />
        <div style="display:flex; gap:8px; margin-top:12px;">
          <van-button block plain type="primary" @click="closePwd">取消</van-button>
          <van-button block type="primary" :disabled="!passwordInput" @click="confirmPwdJoin">确认加入</van-button>
        </div>
      </div>
    </van-popup>
    <van-popup v-model:show="showKickPopup" position="bottom" round style="height: 70%;">
      <div class="kick-popup">
        <div style="padding: 16px; border-bottom: 1px solid #eee;">
          <h3 style="margin: 0; font-size: 16px; font-weight: 500;">选择要踢出的成员</h3>
        </div>
        <div style="padding: 16px; height: calc(100% - 100px); overflow-y: auto;">
          <div v-if="teamMembers.length > 0">
            <div v-for="member in teamMembers" :key="member.id" class="member-item">
              <div class="member-info">
                <div>
                  <div class="member-name">{{ member.username }}</div>
                  <div class="member-account">{{ member.userAccount }}</div>
                </div>
              </div>
              <van-button size="small" type="primary" plain @click="confirmKick(member.id)">
                踢出
              </van-button>
            </div>
          </div>
          <van-empty v-else description="队伍中没有成员" />
        </div>
        <div style="padding: 16px; border-top: 1px solid #eee;">
          <van-button block type="default" @click="closeKickPopup">取消</van-button>
        </div>
      </div>
    </van-popup>
</template>

<script setup lang="ts">
    import { ref ,onMounted, watch } from 'vue';
    import { teamStatusEnum } from '../constants/team';
    import { TeamType } from '../models/team';
    import teamPng from '../assets/teamPng.png';
    import myAxios from '../plugings/myAxios';
    import { useRouter } from 'vue-router';
    const router = useRouter();

    interface TeamCardListProps {
        teamList: TeamType[];
    }

    const props = withDefaults(defineProps<TeamCardListProps>(), {
        // @ts-ignore
        teamList: [] as TeamType[],
    });

    const visibleTeams = ref<TeamType[]>(props.teamList || []);
    watch(() => props.teamList, (newList) => {
        visibleTeams.value = Array.isArray(newList) ? [...newList] : [];
    }, { deep: true });

    //加入队伍的id
    const teamJoinIds = ref([]);
    const listIds = async () => {
        const res = await myAxios.get('/team/list/join/id');
        if(res.code === 200){
            teamJoinIds.value = res.data;
        }else{
            console.error('获取队伍列表失败:', res.message);
        }
    }
    //用户id
    const currentUser = ref();
    const getCurrentUser = async () => {
        const res = await myAxios.get('/user/current');
        if(res.code === 200){
            currentUser.value = res.data;
        } else {
            console.error('获取用户信息失败:', res.message);
        }        
    };
    onMounted( () => {
        getCurrentUser();
        listIds();
    });

    const showPwdPopup = ref(false);
    const passwordInput = ref('');
    const pendingJoinTeamId = ref<number|null>(null);
    const openJoin = (team: TeamType) => {
        pendingJoinTeamId.value = team.id;
        const needPwd = team.status === 2;
        if (needPwd) {
            passwordInput.value = '';
            showPwdPopup.value = true;
        } else {
            doJionTeam(team.id,team.status);
        }
    };
    const closePwd = () => {
        showPwdPopup.value = false;
        passwordInput.value = '';
        pendingJoinTeamId.value = null;
    };
    const confirmPwdJoin = async () => {
        if (!pendingJoinTeamId.value) return;
        await doJionTeam(pendingJoinTeamId.value ,2 , passwordInput.value);
        closePwd();
    };

    // 踢人功能
    const showKickPopup = ref(false);
    const teamMembers = ref([]);
    const pendingKickTeamId = ref<number|null>(null);
    
    const openKickPopup = async (teamId: number) => {
        pendingKickTeamId.value = teamId;
        await getTeamMembers(teamId);
        showKickPopup.value = true;
    };
    
    const closeKickPopup = () => {
        showKickPopup.value = false;
        teamMembers.value = [];
        pendingKickTeamId.value = null;
    };
    
    const getTeamMembers = async (teamId: number) => {
        const res = await myAxios.get('/team/list/user', {
            params: {
                teamId: teamId
            }
        });
        if (res.code === 200) {
            teamMembers.value = res.data;
        } else {
            console.error('获取队伍成员失败:', res.message);
            teamMembers.value = [];
        }
    };
    
    const confirmKick = async (userId: number) => {
        if (!pendingKickTeamId.value) return;
        
        const res = await myAxios.post('/team/quit', {
            teamId: pendingKickTeamId.value,
            userId: userId
        });
        
        if (res.code === 200) {
            console.log('踢出成功');
            // 从列表中移除该成员
            teamMembers.value = teamMembers.value.filter((member: any) => member.id !== userId);
        } else {
            console.error('踢出失败:', res.message);
        }
    };

    const removeTeamById = (id:number) => {
        visibleTeams.value = visibleTeams.value.filter(t => t.id !== id);
    }

    const doJionTeam = async (id:number, status:number, password?:string) => {
        const res = await myAxios.post('/team/join', {
            teamId:id,
            password: password,
            status: status
        });
        if(res.code === 200){
            console.log('加入队伍成功');
            teamJoinIds.value.push(id);
            removeTeamById(id);
        }else if(res.code === 505){
            console.log('密码错误');
        }else{
            console.error('加入队伍失败:', res.message);
        }
    }
    const doQuit = async (id:number) => {
        const res = await myAxios.post('/team/quit', {
            teamId:id
        });
        if(res.code === 200){
            console.log('退出队伍成功');
            teamJoinIds.value = teamJoinIds.value.filter((teamId:number) => teamId !== id);
            removeTeamById(id);
        }else{
            console.error('退出队伍失败:', res.message);
        }
    }
    const doDeleteTeam = async (id:number) => {
        const res = await myAxios.post('/team/delete', {
            id
        });
        if(res.code === 200){
            console.log('解散队伍成功');
            removeTeamById(id);
        }else{
            console.error('解散队伍失败:', res.message);
        }
    }

    const doUpdateTeam = async (id:number) => {
        router.push({
            path: '/team/update',
            query: { 
                id
             }
        });
    }

    const JoiningTeam = (teamId:number) => {
        if(!teamId){
            return false;
        }
        return teamJoinIds.value.includes(teamId);
    }
    //规范日期格式
    const formatDate = (d: string | number | Date) => {
        const date = new Date(d);
        if (isNaN(date.getTime())) return String(d ?? '');
        const y = date.getFullYear();
        const m = date.getMonth() + 1;
        const day = date.getDate();
        return `${y}-${m}-${day}`;
    }
    const normalizeTags = (t: any) => {
        if (!t) return [];
        if (Array.isArray(t)) return t;
        try {
            const v = JSON.parse(t);
            return Array.isArray(v) ? v : [String(v)];
        } catch {
            return [String(t)];
        }
    }
</script>

<style>
 .pwd-popup {
   padding: 16px;
   width: 80vw;
   max-width: 360px;
   box-sizing: border-box;
 }
 
 .kick-popup {
   height: 100%;
   display: flex;
   flex-direction: column;
 }
 
 .member-item {
   display: flex;
   align-items: center;
   justify-content: space-between;
   padding: 12px 0;
   border-bottom: 1px solid #f0f0f0;
 }
 
 .member-info {
   display: flex;
   align-items: center;
   gap: 12px;
 }
 
 .member-avatar {
   width: 40px;
   height: 40px;
   border-radius: 50%;
   object-fit: cover;
   background-color: #f0f0f0;
 }
 
 .member-name {
   font-size: 14px;
   font-weight: 500;
   color: #323233;
 }
 
 .member-account {
   font-size: 12px;
   color: #969799;
   margin-top: 2px;
 }
</style>
