<script setup lang="ts">
import type { Recordable } from '@vben/types';

import type { VbenFormSchema } from '#/adapter/form';

import { computed, ref } from 'vue';

import { ProfilePasswordSetting, z } from '@vben/common-ui';

import { message } from 'ant-design-vue';

import { changePasswordApi } from '#/api';
import { $t } from '#/locales';

const profilePasswordSettingRef = ref();

/** 修改密码表单 */
const formSchema = computed((): VbenFormSchema[] => {
  return [
    {
      fieldName: 'oldPassword',
      label: $t('page.profile.oldPassword'),
      component: 'VbenInputPassword',
      rules: 'required',
      componentProps: {
        placeholder: $t('page.profile.pleaseInputOldPassword'),
      },
    },
    {
      fieldName: 'newPassword',
      label: $t('page.profile.newPassword'),
      component: 'VbenInputPassword',
      rules: 'required',
      componentProps: {
        passwordStrength: true,
        placeholder: $t('page.profile.pleaseInputNewPassword'),
      },
    },
    {
      fieldName: 'confirmPassword',
      label: $t('page.profile.confirmPassword'),
      component: 'VbenInputPassword',
      componentProps: {
        passwordStrength: true,
        placeholder: $t('page.profile.pleaseInputConfirmPassword'),
      },
      dependencies: {
        rules(values) {
          const { newPassword } = values;
          return z
            .string({ required_error: $t('page.profile.pleaseInputConfirmPassword') })
            .min(1, { message: $t('page.profile.pleaseInputConfirmPassword') })
            .refine((value) => value === newPassword, {
              message: $t('page.profile.passwordMismatch'),
            });
        },
        triggerFields: ['newPassword'],
      },
    },
  ];
});

/**
 * 提交修改密码
 */
async function handleSubmit(values: Recordable<any>) {
  try {
    await changePasswordApi({
      oldPassword: values.oldPassword,
      newPassword: values.newPassword,
    });
    message.success($t('page.profile.passwordChanged'));
    // 清空表单，避免密码留在页面上
    profilePasswordSettingRef.value?.getFormApi().setValues({
      oldPassword: '',
      newPassword: '',
      confirmPassword: '',
    });
  } catch (error) {
    console.error('修改密码失败:', error);
  }
}
</script>
<template>
  <ProfilePasswordSetting
    ref="profilePasswordSettingRef"
    class="w-1/3"
    :form-schema="formSchema"
    @submit="handleSubmit"
  />
</template>
