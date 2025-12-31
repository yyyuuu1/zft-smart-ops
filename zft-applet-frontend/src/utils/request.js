import axios from 'axios';

// 创建axios实例
const request = axios.create({
  baseURL: 'http://localhost:9008', // 后端API的基础URL - 端口9008
  timeout: 10000, // 请求超时时间
  headers: {
    'Content-Type': 'application/json'
  }
});

// 请求拦截器
request.interceptors.request.use(
  config => {
    // 可以在这里添加请求头等操作
    return config;
  },
  error => {
    console.error('请求错误:', error);
    return Promise.reject(error);
  }
);

// 响应拦截器
request.interceptors.response.use(
  res => {
    // 对响应数据做处理
    return res.data;
  },
  error => {
    console.error('响应错误:', error);
    return Promise.reject(error);
  }
);

export default request;
