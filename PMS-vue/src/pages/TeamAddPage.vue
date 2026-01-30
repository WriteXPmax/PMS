<template>
    <div id="teamAdd">
        <van-form @submit="onSubmit">
            <van-cell-group inset>
                <van-field
                v-model="addTeamData.name"
                name="name"
                label="队伍名"
                placeholder="请输入队伍名称"
                :rules="[{ required: true, message: '请填写队伍名称' }]"
                />
                <van-field
                    v-model="addTeamData.description"
                    rows="4"
                    autosize
                    name="description"
                    label="队伍描述"
                    type="textarea"
                    :placeholder="请输入队伍描述"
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
                        v-model="addTeamData.expireTime"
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
                    :model-value="tagsDisplay"
                    placeholder="请选择标签"
                    @click="toEditTags"
                />
                <van-row v-if="tagsArray.length" gutter="8" style="margin: 8px 16px 0;">
                    <van-col v-for="tag in tagsArray" :key="tag" style="padding-bottom: 8px;">
                        <van-tag size="small" type="primary">{{ tag }}</van-tag>
                    </van-col>
                </van-row>
                <van-field name="stepper" label="最大人数">
                    <template #input>
                        <van-stepper v-model="addTeamData.maxNum" max="15" min="3"/>
                    </template>
                </van-field>
                <van-field name="radio" label="状态">
                    <template #input>
                        <van-radio-group v-model="addTeamData.status" direction="horizontal">
                            <van-radio name="0">公开</van-radio>
                            <van-radio name="1">私有</van-radio>
                            <van-radio name="2">公开加密</van-radio>
                        </van-radio-group>
                    </template>
                </van-field>
                <van-field
                    v-if="addTeamData.status === '2' || addTeamData.status === '3'"
                    v-model="addTeamData.password"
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
    import  { ref, computed, watch, onMounted } from 'vue';
    import { useRouter, useRoute } from 'vue-router';
    import myAxios from '../plugings/myAxios';
    const router = useRouter();
    const route = useRoute();
    const showPicker = ref(false);
    const CACHE_KEY = 'TEAM_ADD_FORM_CACHE';

    const initFormData = {
        "description": "",
        "expireTime": null,
        "maxNum": 3,
        "name": "",
        "password": "",
        "status": 0,
        tags:"[]"
    }

    const nowDate = new Date();
    const addTeamData = ref({...initFormData});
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
        if (isNaN(date.getTime())) return '';
        const y = date.getFullYear();
        const m = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        const h = String(date.getHours()).padStart(2, '0');
        const min = String(date.getMinutes()).padStart(2, '0');
        const sec = String(date.getSeconds()).padStart(2, '0');
        return `${y}-${m}-${day} ${h}:${min}:${sec}`;
    };
    const expireTimeDisplay = computed(() => {
        const v: any = (addTeamData.value as any)?.expireTime;
        return v ? formatDateTime(v) : '';
    });
    const tagsDisplay = computed(() => {
        const v: any = (addTeamData.value as any)?.tags;
        try {
            const arr = typeof v === 'string' ? JSON.parse(v) : (Array.isArray(v) ? v : []);
            return Array.isArray(arr) ? arr.join('、') : '';
        } catch {
            return '';
        }
    });
    const tagsArray = computed(() => {
        const v: any = (addTeamData.value as any)?.tags;
        try {
            return typeof v === 'string' ? JSON.parse(v) : (Array.isArray(v) ? v : []);
        } catch {
            return [];
        }
    });
    const saveFormCache = () => {
        try {
            const copy: any = { ...(addTeamData.value as any) };
            sessionStorage.setItem(CACHE_KEY, JSON.stringify(copy));
        } catch {}
    };
    const toEditTags = () => {
        saveFormCache();
        const tags = (addTeamData.value as any)?.tags ?? '[]';
        router.push({
            path: '/team/edit/tags',
            query: {
                from: 'add',
                tags
            }
        });
    };
    watch(
        () => route.query.tags,
        (newVal: any) => {
            if (newVal !== undefined) {
                (addTeamData.value as any).tags = typeof newVal === 'string' ? newVal : JSON.stringify(newVal);
            }
        }
    );
    // 恢复缓存的表单（从标签页返回后避免数据丢失）
    try {
        const cached = sessionStorage.getItem(CACHE_KEY);
        if (cached) {
            const parsed: any = JSON.parse(cached);
            if (parsed?.expireTime) {
                const dt = parseDateLoose(parsed.expireTime);
                parsed.expireTime = dt || parsed.expireTime;
            }
            (addTeamData.value as any) = { ...initFormData, ...parsed };
        }
    } catch {}
    onMounted(() => {
        const tq: any = route.query.tags;
        if (tq !== undefined) {
            (addTeamData.value as any).tags = typeof tq === 'string' ? tq : JSON.stringify(tq);
        }
    });

    const onSubmit = async () => {
        const form = addTeamData.value;
        console.log('提交的表单数据：', form);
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
        // 3. 最大人数在3-15之间
        if (form.maxNum < 3 || form.maxNum > 15) {
            console.log('校验失败：最大人数需在3到15之间');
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
        const res = await myAxios.post("/team/add", payload); 
        if (res.code === 200 && res.data) {
            console.log('队伍创建成功');
            sessionStorage.removeItem(CACHE_KEY);
            router.push('/user/team/create')
        } else {
            console.log('创建失败');
        }    
            
    };
</script>

<style>

</style>
