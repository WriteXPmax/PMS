<template>
    <div id="teamAdd">
        <van-form @submit="onSubmit">
            <van-cell-group inset>
                <van-field
                v-model="updateTeamData.name"
                name="name"
                label="队伍名"
                placeholder="请输入队伍民"
                :rules="[{ required: true, message: '请填写账号' }]"
                />
                <van-field
                    v-model="updateTeamData.description"
                    rows="4"
                    autosize
                    name="description"
                    label="队伍描述"
                    type="textarea"
                    :placeholder=" 请输入队伍描述"
                />
                <van-field
                    is-link
                    readonly
                    name="datetimePicker"
                    label="过期时间"
                    :model-value="expireTimeDisplay"
                    placeholder="请选择过期时间"
                    @click="showPicker = true"
                />
                <van-popup v-model:show="showPicker" position="bottom">
                    <van-datetime-picker
                        v-model="updateTeamData.expireTime"
                        @confirm="showPicker = false"
                        type="datetime"
                        title="选择过期时间"
                        :min-date="nowDate"
                    />
                </van-popup>
                <van-field
                    is-link
                    readonly
                    name="tags"
                    label="队伍标签"
                    placeholder="请选择标签"
                    @click="toEditTags"
                />
                <van-row v-if="tagsArray.length" gutter="8" style="margin: 8px 16px 0;">
                    <van-col v-for="tag in tagsArray" :key="tag" style="padding-bottom: 8px;">
                        <van-tag size="small" type="primary">{{ tag }}</van-tag>
                    </van-col>
                </van-row>
                <van-field name="radio" label="状态">
                    <template #input>
                        <van-radio-group v-model="updateTeamData.status" direction="horizontal">
                            <van-radio name="0">公开</van-radio>
                            <van-radio name="1">私有</van-radio>
                            <van-radio name="2">公开加密</van-radio>
                        </van-radio-group>
                    </template>
                </van-field>
                <van-field
                    v-if="updateTeamData.status === '2'"
                    v-model="updateTeamData.password"
                    type="password"
                    name="password"
                    label="密码"
                    placeholder="请输入密码"
                    :rules="[{ required: true, message: '请填写密码' }]"
                />
            </van-cell-group>
            <div style="margin: 16px;">
                <van-button round block type="primary" native-type="submit">
                    提交
                </van-button>
            </div>
        </van-form>
    </div>
</template>

<script setup lang="ts">
    import  { ref , onMounted, computed, watch } from 'vue';
    import { useRouter } from 'vue-router';
    import myAxios from '../plugings/myAxios';
    const router = useRouter();
    const showPicker = ref(false);

    const nowDate = new Date();
    const updateTeamData = ref({});
    const id = router.currentRoute.value.query.id;
    const parseDateLoose = (d: any) => {
        try {
            if (d instanceof Date && !isNaN(d.getTime())) return d;
            const direct = new Date(d);
            if (!isNaN(direct.getTime())) return direct;
            if (typeof d === 'string') {
                const s = d.trim();
                const isoLike = s.replace(' ', 'T');
                const tryIso = new Date(isoLike);
                if (!isNaN(tryIso.getTime())) return tryIso;
                const m = s.match(/^(\d{4})[-\/](\d{2})[-\/](\d{2})[ T](\d{2}):(\d{2})(?::(\d{2}))?$/);
                if (m) {
                    const y = Number(m[1]);
                    const mo = Number(m[2]) - 1;
                    const da = Number(m[3]);
                    const h = Number(m[4]);
                    const mi = Number(m[5]);
                    const se = Number(m[6] ?? '0');
                    const built = new Date(y, mo, da, h, mi, se);
                    if (!isNaN(built.getTime())) return built;
                }
            }
        } catch {}
        return undefined as any;
    };
    const formatDateTime = (d: any) => {
        const date = new Date(d);
        if (isNaN(date.getTime())) return String(d ?? '');
        const y = date.getFullYear();
        const m = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        const h = String(date.getHours()).padStart(2, '0');
        const min = String(date.getMinutes()).padStart(2, '0');
        const sec = String(date.getSeconds()).padStart(2, '0');
        return `${y}-${m}-${day} ${h}:${min}:${sec}`;
    };
    const expireTimeDisplay = computed(() => {
        const v: any = (updateTeamData.value as any)?.expireTime;
        const raw: any = (updateTeamData.value as any)?.expireTimeRaw;
        if (v) return formatDateTime(v);
        if (raw) {
            const p = parseDateLoose(raw);
            return p ? formatDateTime(p) : String(raw ?? '');
        }
        return '';
    });
    const tagsDisplay = computed(() => {
        const v: any = (updateTeamData.value as any)?.tags;
        try {
            const arr = typeof v === 'string' ? JSON.parse(v) : (Array.isArray(v) ? v : []);
            return Array.isArray(arr) ? arr.join('、') : '';
        } catch {
            return '';
        }
    });
    const tagsArray = computed(() => {
        const v: any = (updateTeamData.value as any)?.tags;
        try {
            return typeof v === 'string' ? JSON.parse(v) : (Array.isArray(v) ? v : []);
        } catch {
            return [];
        }
    });
    const toEditTags = () => {
        const tags = (updateTeamData.value as any)?.tags ?? '[]';
        router.push({
            path: '/team/edit/tags',
            query: {
                id,
                tags
            }
        });
    };

    onMounted( async () => {
        if(id<=0){
            console.log('无效的队伍ID');
            return;
        }
        const res = await myAxios.get('/team/get', {
            params: {
                id: id
            }
        });

        if(res.code === 200 && res.data){
            const data = res.data;
            if (data?.expireTime) {
                (data as any).expireTimeRaw = data.expireTime;
                const parsed = parseDateLoose(data.expireTime);
                if (parsed) {
                    data.expireTime = parsed;
                } else {
                    data.expireTime = undefined;
                }
            }
            if (data?.status !== undefined) {
                data.status = String(data.status);
            }
            (updateTeamData.value as any) = data;
            const tagsParam: any = router.currentRoute.value.query.tags;
            if (tagsParam !== undefined) {
                (updateTeamData.value as any).tags = typeof tagsParam === 'string' ? tagsParam : JSON.stringify(tagsParam);
            }
            console.log('获取队伍信息成功:', updateTeamData.value);
        } else {
            console.log('获取队伍信息失败:', res.message);
        }
    });
    watch(
        () => router.currentRoute.value.query.tags,
        (newVal) => {
            if (newVal !== undefined) {
                (updateTeamData.value as any).tags = typeof newVal === 'string' ? newVal : JSON.stringify(newVal);
            }
        }
    );

    const onSubmit = async () => {
        const form: any = updateTeamData.value;
        // 1. 队伍名必填
        if (!form.name) {
            console.log('校验失败：请填写队伍名');
            return;
        }
        // 2. 过期时间必选
        if (!form.expireTime) {
            console.log('校验失败：请选择过期时间');
            return;
        }
        if (form.status === '2' && !form.password) {
            console.log('校验失败：加密队伍请填写密码');
            return;
        }
        const payload: any = {
            ...form,
            expireTime: form.expireTime,
            status: Number(form.status),
            tags: typeof form.tags === 'string' ? form.tags : JSON.stringify(form.tags || [])
        };
        const res = await myAxios.post("/team/update", payload); 
        if (res.code === 200 && res.data) {
            console.log('队伍更新成功');
            router.push({ path: '/user/team/create', replace: true });
        } else {
            console.log('更新失败');
        }    
            
    };
</script>

<style>

</style>
