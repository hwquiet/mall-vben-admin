/**
 * 该文件可自行根据业务逻辑进行调整
 */
import type { RequestClientOptions } from '@vben/request';

import { useAppConfig } from '@vben/hooks';
import { preferences } from '@vben/preferences';
import {
  defaultResponseInterceptor,
  errorMessageResponseInterceptor,
  RequestClient,
} from '@vben/request';
import { useAccessStore } from '@vben/stores';

import { message } from 'ant-design-vue';

import { useAuthStore } from '#/store';

const { apiURL } = useAppConfig(import.meta.env, import.meta.env.PROD);

function createRequestClient(baseURL: string, options?: RequestClientOptions) {
  const client = new RequestClient({
    ...options,
    baseURL,
  });

  /** 是否正在处理登录过期，避免并发请求重复提示和跳转 */
  let isHandlingLoginExpired = false;

  /**
   * 登录过期处理：提示用户并重定向到登录页
   *
   * @param msg 提示信息（优先使用后端 NotLoginException 返回的消息）
   */
  async function handleLoginExpired(msg: string) {
    if (isHandlingLoginExpired) {
      return;
    }
    isHandlingLoginExpired = true;
    try {
      message.error(msg);
      const accessStore = useAccessStore();
      const authStore = useAuthStore();
      // 清除本地 token，logout 内会重置所有状态并跳转登录页
      accessStore.setAccessToken(null);
      await authStore.logout();
    } catch (error) {
      // 跳转失败时不阻断原始 401 错误的抛出
      console.error('处理登录过期失败:', error);
    } finally {
      // 延迟释放，避免同一时刻的并发 401 重复提示
      setTimeout(() => {
        isHandlingLoginExpired = false;
      }, 3000);
    }
  }

  function formatToken(token: null | string) {
    return token ? `Bearer ${token}` : null;
  }

  // 请求头处理
  client.addRequestInterceptor({
    fulfilled: async (config) => {
      const accessStore = useAccessStore();

      config.headers.Authorization = formatToken(accessStore.accessToken);
      config.headers['Accept-Language'] = preferences.app.locale;
      return config;
    },
  });

  // 处理返回的响应数据格式
  // 后端使用 code: 200 表示成功
  client.addResponseInterceptor(
    defaultResponseInterceptor({
      codeField: 'code',
      dataField: 'data',
      successCode: 200,
    }),
  );

  // 未登录 / 登录过期处理
  // 后端捕获 NotLoginException 后返回 HTTP 401 + ApiResponse，
  // 这里取出后端提示信息，提示用户并重定向到登录页
  client.addResponseInterceptor({
    rejected: async (error) => {
      if (error?.response?.status === 401) {
        const responseData = error.response.data ?? {};
        const errorMessage =
          responseData?.message ??
          responseData?.error ??
          '登录已过期，请重新登录';
        await handleLoginExpired(errorMessage);
      }
      throw error;
    },
  });

  // 通用的错误处理,如果没有进入上面的错误处理逻辑，就会进入这里
  client.addResponseInterceptor(
    errorMessageResponseInterceptor((msg: string, error) => {
      // 401 已在登录过期拦截器中统一提示并跳转登录页，这里不再重复提示
      if (error?.response?.status === 401) {
        return;
      }
      // 这里可以根据业务进行定制,你可以拿到 error 内的信息进行定制化处理，根据不同的 code 做不同的提示，而不是直接使用 message.error 提示 msg
      // 当前mock接口返回的错误字段是 error 或者 message
      const responseData = error?.response?.data ?? {};
      const errorMessage = responseData?.error ?? responseData?.message ?? '';
      // 如果没有错误信息，则会根据状态码进行提示
      message.error(errorMessage || msg);
    }),
  );

  return client;
}

export const requestClient = createRequestClient(apiURL, {
  responseReturn: 'data',
});

export const baseRequestClient = new RequestClient({ baseURL: apiURL });
