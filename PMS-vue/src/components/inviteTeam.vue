<template>
  <van-popup v-model:show="innerShow" position="bottom" round>
    <div style="padding: 16px;">
      <van-divider content-position="left">选择队伍</van-divider>
      <van-radio-group v-model="selectedTeamId">
        <van-cell-group inset>
          <van-cell
            v-for="team in teamList"
            :key="team.id"
            :title="team.name"
            :label="team.description"
            clickable
            @click="selectedTeamId = team.id"
          >
            <template #right-icon>
              <van-radio :name="team.id" />
            </template>
          </van-cell>
        </van-cell-group>
      </van-radio-group>
      <div style="margin-top: 16px; display: flex; gap: 8px;">
        <van-button block plain type="primary" @click="close">取消</van-button>
        <van-button block type="primary" :disabled="!selectedTeamId" @click="confirm">邀请</van-button>
      </div>
    </div>
  </van-popup>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue';
import myAxios from '../plugings/myAxios';

const props = defineProps<{
  show: boolean,
  userId: number | string | null
}>();
const emit = defineEmits<{
  (e: 'update:show', val: boolean): void
  (e: 'confirm', payload: { teamId: number, userId: number | string | null }): void
}>();

const innerShow = ref(false);
watch(() => props.show, (v) => innerShow.value = v, { immediate: true });
watch(innerShow, (v) => {
  emit('update:show', v);
  if (v) {
    loadTeams();
  }
});

const teamList = ref();
const selectedTeamId = ref<number | null>(null);

//展示可以邀请的队伍
const loadTeams = async () => {
  const res = await myAxios.get('/team/list/invite', { params: { acceptId: props.userId } });
  if (res && res.code === 200) {
    teamList.value = res.data || [];
  } else {
    teamList.value = [];
  }
};

watch(() => props.userId, (id) => {
  if (innerShow.value && id) {
    loadTeams();
  }
});

const close = () => {
  innerShow.value = false;
};
const confirm = () => {
  if (!selectedTeamId.value) return;
  emit('confirm', { teamId: selectedTeamId.value, userId: props.userId });
  innerShow.value = false;
};
</script>

<style>

</style>
