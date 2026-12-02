<script setup lang="ts">
import type { ProfileInfo } from '#/api';

import type { Recordable } from '@vben/types';

import type { VbenFormSchema } from '#/adapter/form';

import { computed, onMounted, ref } from 'vue';

import { ProfileBaseSetting } from '@vben/common-ui';

import { message } from 'ant-design-vue';

import { getProfileApi, updateProfileApi } from '#/api';
import { $t } from '#/locales';
import { useAuthStore } from '#/store';

const authStore = useAuthStore();
const profileBaseSettingRef = ref();

/** 基本资料表单 */
const formSchema = computed((): VbenFormSchema[] => {
  return [
    {
      fieldName: 'username',
      component: 'Input',
      label: $t('page.profile.username'),
      componentProps: {
        disabled: true,
      },
    },
    {
      fieldName: 'realName',
      component: 'Input',
      label: $t('page.profile.realName'),
      rules: 'required',
      componentProps: {
        placeholder: $t('page.profile.pleaseInputRealName'),
      },
    },
    {
      fieldName: 'phone',
      component: 'Input',
      label: $t('page.profile.phone'),
      componentProps: {
        placeholder: $t('page.profile.pleaseInputPhone'),
      },
    },
    {
      fieldName: 'email',
      component: 'Input',
      label: $t('page.profile.email'),
      componentProps: {
        placeholder: $t('page.profile.pleaseInputEmail'),
      },
    },
    {
      fieldName: 'deptName',
      component: 'Input',
      label: $t('page.profile.dept'),
      componentProps: {
        disabled: true,
      },
    },
    {
      fieldName: 'roleNames',
      component: 'Input',
      label: $t('page.profile.roles'),
      componentProps: {
        disabled: true,
      },
    },
  ];
});

/**
 * 将个人资料回填到表单
 */
function fillForm(data: ProfileInfo) {
  profileBaseSettingRef.value?.getFormApi().setValues({
    username: data.username,
    realName: data.realName ?? '',
    phone: data.phone ?? '',
    email: data.email ?? '',
    deptName: data.deptName ?? '',
    roleNames: (data.roleNames?.length ? data.roleNames : data.roles).join('、'),
  });
}

onMounted(async () => {
  try {
    fillForm(await getProfileApi());
  } catch (error) {
    console.error('加载个人资料失败:', error);
  }
});

/**
 * 提交基本资料
 */
async function handleSubmit(values: Recordable<any>) {
  try {
    const updated = await updateProfileApi({
      realName: values.realName,
      phone: values.phone ?? '',
      email: values.email ?? '',
    });
    fillForm(updated);
    // 同步刷新顶部用户信息
    await authStore.fetchUserInfo();
    message.success($t('page.profile.updateSuccess'));
  } catch (error) {
    console.error('更新个人资料失败:', error);
  }
}
</script>
<template>
  <ProfileBaseSetting
    ref="profileBaseSettingRef"
    :form-schema="formSchema"
    @submit="handleSubmit"
  />
</template>
