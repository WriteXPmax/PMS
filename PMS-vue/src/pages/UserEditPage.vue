<template>
  <van-form @submit="onSubmit">
    <van-cell-group inset>
      <template v-if="editUser.editKey === 'gender'">
        <van-radio-group v-model="editUser.currentValue" direction="horizontal">
          <van-radio :name="0">女</van-radio>
          <van-radio :name="1">男</van-radio>
        </van-radio-group>
      </template>
      <template v-else-if="editUser.editKey === 'password'">
        <van-field
          v-model="passwordForm.oldPassword"
          type="password"
          name="oldPassword"
          label="旧密码"
          placeholder="请输入旧密码"
          :rules="[{ required: true, message: '请输入旧密码' }]"
        />
        <van-field
          v-model="passwordForm.newPassword"
          type="password"
          name="newPassword"
          label="新密码"
          placeholder="请输入新密码"
          :rules="[{ required: true, message: '请输入新密码' }]"
        />
        <van-field
          v-model="passwordForm.confirmPassword"
          type="password"
          name="confirmPassword"
          label="确认密码"
          placeholder="请确认新密码"
          :rules="[{ required: true, message: '请确认新密码' }]"
        />
      </template>
      <template v-else>
        <van-field
          v-model="editUser.currentValue"
          :name="editUser.editKey"
          :label="editUser.editName"
          :placeholder="`请输入${editUser.editName}`"
        />
      </template>
    </van-cell-group>
    <div style="margin: 16px;">
      <van-button round block type="primary" native-type="submit">
        确认修改
      </van-button>
    </div>
  </van-form>
</template>

<script setup lang="ts">
    import { useRoute, useRouter } from 'vue-router';
    import { ref } from 'vue';
    import myAxios from '../plugings/myAxios';

    const route = useRoute();
    const router = useRouter();

    const initialKey = route.query.editKey as string;
    const initialValue = route.query.currentValue as any;
    const editUser = ref({
        editKey: initialKey,
        editName: route.query.editName,
        currentValue: initialKey === 'gender' ? Number(initialValue) : initialValue
    })

    const passwordForm = ref({
        newPassword: '',
        confirmPassword: '',
        oldPassword: ''
    })
    

    const onSubmit = async () => {
        const User = await myAxios.get('/user/current');
      
        if (editUser.value.editKey === 'password') {
            // 更新密码逻辑
            if (!passwordForm.value.newPassword || !passwordForm.value.confirmPassword || !passwordForm.value.oldPassword) {
                console.error('请输入新密码、确认密码和旧密码');
                return;
            }
            
            if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
                console.error('两次输入的新密码不一致');
                return;
            }
            
            const res = await myAxios.post('/user/update/password', {
                id: User.data.id,
                newPassword: passwordForm.value.newPassword,
                oldPassword: passwordForm.value.oldPassword
            })
            if(res.code === 200){
                router.back();
            } else {
                console.error('修改失败:', res.message);
                if (res.code === 503 && res.message === 'passwordError') {
                    console.error('旧密码错误，请检查输入的旧密码是否正确');
                }
            }
        } else {
            // 其他字段更新逻辑
            const payloadValue = editUser.value.editKey === 'gender'
              ? Number(editUser.value.currentValue)
              : editUser.value.currentValue;
            const res = await myAxios.post('/user/update', {
                id: User.data.id,
                [editUser.value.editKey as string]: payloadValue
            })
            if(res.code === 200){
                router.back();
            } else {
                console.error('修改失败:', res.message);
            }
        }
    }
</script>

<style>

</style>
