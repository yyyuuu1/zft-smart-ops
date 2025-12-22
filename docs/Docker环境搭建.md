# 1.卸载旧版
首先如果系统中已经存在旧的Docker，则先卸载：

```plain
yum remove docker \
    docker-client \
    docker-client-latest \
    docker-common \
    docker-latest \
    docker-latest-logrotate \
    docker-logrotate \
    docker-engine \
    docker-selinux
```

# 2.配置Docker的yum库
首先要安装一个yum工具

```plain
sudo yum install -y yum-utils device-mapper-persistent-data lvm2
```

安装成功后，执行命令，配置Docker的yum源（已更新为阿里云源）：

```plain
sudo yum-config-manager --add-repo https://mirrors.aliyun.com/docker-ce/linux/centos/docker-ce.repo

sudo sed -i 's+download.docker.com+mirrors.aliyun.com/docker-ce+' /etc/yum.repos.d/docker-ce.repo
```

更新yum，建立缓存

```plain
sudo yum makecache fast
```

# 3.安装Docker
最后，执行命令，安装Docker

```plain
yum install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
```

# 4.启动和校验
```plain
# 启动Docker
systemctl start docker

# 停止Docker
systemctl stop docker

# 重启
systemctl restart docker

# 设置开机自启
systemctl enable docker

# 执行docker ps命令，如果不报错，说明安装启动成功
docker ps
```

# 5.配置镜像加速
这里以阿里云镜像加速为例。

## 5.1.注册阿里云账号
首先访问阿里云网站:

[https://www.aliyun.com/](https://www.aliyun.com/)

注册一个账号。

## 5.2.开通镜像服务
在首页的产品中，找到阿里云的**容器镜像服务**：

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766369912310-6679c985-4f09-43a3-96ff-f31ba831e66a.png)

点击后进入控制台：

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766369912567-b2045fc5-2fa7-44bb-bdce-3031981befe3.png)

首次可能需要选择立刻开通，然后进入控制台。

## 5.3.配置镜像加速
找到**镜像工具**下的**镜像****加速器**：

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766369912508-4958f5de-8bb0-4af9-b17b-43c65b53c3d7.png)

页面向下滚动，即可找到配置的文档说明：

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766369912360-a949019f-ad8c-4e01-8423-646131eb9d52.png)

具体命令如下：

```plain
# 创建目录
mkdir -p /etc/docker

# 复制内容，注意把其中的镜像加速地址改成你自己的
tee /etc/docker/daemon.json <<-'EOF'
{
  "registry-mirrors": ["https://xxxx.mirror.aliyuncs.com"]
}
EOF

# 重新加载配置
systemctl daemon-reload

# 重启Docker
systemctl restart docker
```

