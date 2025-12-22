# <font style="color:rgb(51, 51, 51);">1.准备Linux环境</font>
## <font style="color:rgb(51, 51, 51);">1.1.安装VMware</font>
<font style="color:rgb(51, 51, 51);">VMware是业界最好用的虚拟机软件之一。</font>

<font style="color:rgb(51, 51, 51);">windows版本的网站如下：</font>

[<font style="color:rgb(65, 131, 196);">https://www.vmware.com/cn/products/workstation-pro/workstation-pro-evaluation.html</font>](https://www.vmware.com/cn/products/workstation-pro/workstation-pro-evaluation.html)

<font style="color:rgb(51, 51, 51);">Mac下也有对应版本，叫做VMware Fusion：</font>

[<font style="color:rgb(65, 131, 196);">https://www.vmware.com/cn/products/fusion.html</font>](https://www.vmware.com/cn/products/fusion.html)

<font style="background-color:rgb(255, 245, 235);">特别注意，Windows10以上版本操作系统需要下载安装VMware Workstation Pro16及以上版本，安装方式此处略。</font>

<font style="color:rgb(51, 51, 51);">如果自己电脑上已经有了低版本的VMware，则需要先卸载，再重新安装。卸载过程比较麻烦。</font>

### <font style="color:rgb(51, 51, 51);">1.1.1.卸载旧版VMware（可选）</font>
<font style="color:rgb(51, 51, 51);">首先，在控制面板找到程序和功能选项，找到VMware，进行卸载操作：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368058015-230367d9-0314-45a6-b74a-b1e4fbf5069e.png)

<font style="color:rgb(51, 51, 51);">弹出确认框, 点击"下一步":</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368058119-e8a02a67-9e4c-41d0-ad43-de6e12ec9695.png)

<font style="color:rgb(51, 51, 51);">下一步之后, 选择删除:</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368058310-52905104-1255-4f0a-b51e-0bee04f11735.png)

<font style="color:rgb(51, 51, 51);">接下来，按照提示完成卸载操作即可。</font>

<font style="color:rgb(51, 51, 51);">卸载完成后，还需要看看VMware的安装目录是否有旧数据，一并清理掉。</font>

<font style="color:rgb(51, 51, 51);">比如安装在</font>**<font style="color:rgb(51, 51, 51);">C盘的*</font>**<font style="color:rgb(51, 51, 51);">*Program Files</font><font style="color:rgb(51, 51, 51);">(</font><font style="color:rgb(51, 51, 51);">x86</font><font style="color:rgb(51, 51, 51);">)**：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368057979-89fd9526-41ff-45e3-b4f0-f4311f3c4bb0.png)

<font style="color:rgb(51, 51, 51);">则需要直接删除整个VMware目录：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368058046-0c88c36f-4ca4-4c16-9ed2-cff43d730f9e.png)

<font style="color:rgb(51, 51, 51);">接下来要清理注册表：</font>

<font style="color:rgb(51, 51, 51);">首先，按住Windows + R , 在弹出框中输入 "regedit" 调出注册表：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368058887-84e0cf68-7fdf-42a3-8d83-0e2d01502474.png)

<font style="color:rgb(51, 51, 51);">进入注册表编辑器，如图：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368058852-0e3cb858-092c-4462-8299-f8126ed65214.png)

<font style="color:rgb(51, 51, 51);">打开</font>`<font style="color:rgb(51, 51, 51);background-color:rgb(243, 244, 244);">**HKEY_CURRENT_USER**</font>`<font style="color:rgb(51, 51, 51);">文件夹，找到</font>`<font style="color:rgb(51, 51, 51);background-color:rgb(243, 244, 244);">**Software**</font>`<font style="color:rgb(51, 51, 51);">文件夹并打开</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368059193-54c5dff7-4885-45e5-8139-a97815bbf8dc.png)

<font style="color:rgb(51, 51, 51);">找到“VMware.Inc”，右键删除：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368058932-0c288341-9b0a-4cbd-8262-f505a0637c6c.png)

### <font style="color:rgb(51, 51, 51);">1.1.2.安装VMware</font>
<font style="color:rgb(51, 51, 51);">安装步骤略 - 网上有教程</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368058930-ae816fea-1843-41d7-a15d-8d18bc1e38d4.png)

### <font style="color:rgb(51, 51, 51);">1.1.3.常见错误</font>
<font style="color:rgb(51, 51, 51);">如果VMware虚拟机运行报错，例如：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368060258-62e43555-e958-4f7f-bd0b-7e0b04c040d0.png)

<font style="color:rgb(51, 51, 51);">这个是由于英特尔的虚拟化技术, 没有开启, 需要进入系统的BIOS界面 , 开启英特尔的虚拟化技术 ; 不同的电脑型号 , 进入BIOS界面的方式不同, 需要百度查询一下自己电脑的型号 , 如何进BIOS ;</font>

<font style="color:rgb(51, 51, 51);">windows10系统可以参考: </font>[<font style="color:rgb(65, 131, 196);">https://blog.csdn.net/biu_code/article/details/107504627</font>](https://blog.csdn.net/biu_code/article/details/107504627)

<font style="color:rgb(51, 51, 51);">以ThinkPad为例，如图：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368060070-84cd9f28-a8ba-43ad-91dd-bccf2fbc8e7a.png)

## <font style="color:rgb(51, 51, 51);">1.2.创建虚拟机</font>
<font style="color:rgb(51, 51, 51);">Centos7是比较常用的一个Linux发行版本，在国内的使用比例还是比较高的。</font>

<font style="color:rgb(51, 51, 51);">首先要下载一个Centos7的iso文件，建议使用一个mini的版本，体积不到1G，推荐使用：</font>

<font style="color:rgb(51, 51, 51);">我们在VMware《主页》界面中点击《创建新的虚拟机》按钮：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368060111-0b242a4d-e19b-4b69-b979-62b5e53afe4f.png)

<font style="color:rgb(51, 51, 51);">然后会弹出一个窗口，我们直接点击下一步：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368060232-1b9e6acf-38f1-4e4e-84fa-cec3efba8f72.png)

<font style="color:rgb(51, 51, 51);">然后页面中选择你准备好的ISO文件，继续点击下一步：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368060816-eb985a20-2227-4c57-a2b6-b4778eca31f2.png)

<font style="color:rgb(51, 51, 51);">然后填写</font>`<font style="color:rgb(51, 51, 51);background-color:rgb(243, 244, 244);">虚拟机的名称</font>`<font style="color:rgb(51, 51, 51);">以及虚拟机将来</font>`<font style="color:rgb(51, 51, 51);background-color:rgb(243, 244, 244);">保存的位置</font>`<font style="color:rgb(51, 51, 51);">：</font>

<font style="color:rgb(51, 51, 51);">再次下一步，填写虚拟机磁盘大小。这里建议给大一点，否则将来不够用调整起来麻烦。而且这里设置大小并不是立刻占用这么多，而是设置一个上限：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368060798-d105583c-fed4-4315-af75-89efb1377a31.png)

<font style="color:rgb(51, 51, 51);">继续下一步，然后选择虚拟机硬件设置：</font>

<font style="color:rgb(51, 51, 51);">在弹出的窗口中设置虚拟机硬件，建议CPU给到4核，内存给到8G：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368060791-912d7a3a-8aee-403b-aa0e-a713aab156dd.png)

<font style="color:rgb(51, 51, 51);">配置完成后，点击</font>`<font style="color:rgb(51, 51, 51);background-color:rgb(243, 244, 244);">关闭</font>`<font style="color:rgb(51, 51, 51);">，回到上一页面，继续点击</font>`<font style="color:rgb(51, 51, 51);background-color:rgb(243, 244, 244);">完成</font>`<font style="color:rgb(51, 51, 51);">：</font>

<font style="color:rgb(51, 51, 51);">虚拟机就创建完毕了：</font>

## <font style="color:rgb(51, 51, 51);">1.3.安装Centos7</font>
<font style="color:rgb(51, 51, 51);">接下来，我们启动刚刚创建的虚拟机，开始安装Centos7系统：</font>

<font style="color:rgb(51, 51, 51);">启动后需要选择安装菜单，将鼠标移入黑窗口中后，将无法再使用鼠标，需要按上下键选择菜单。选中Install Centos 7 后按下回车：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368061275-c53d9005-c097-4383-a7a4-9c56943fe900.png)

<font style="color:rgb(51, 51, 51);">然后会提示我们按下enter键继续：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368061453-1eb6d362-707d-4923-bca8-fa1e916274ed.png)

<font style="color:rgb(51, 51, 51);">过一会儿后，会进入语言选择菜单，这里可以使用鼠标选择。选择中文-简体中文，然后继续：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368061782-d2805e2c-4b6c-4bd8-9d62-b6cee22afac8.png)

<font style="color:rgb(51, 51, 51);">接下来，会进入安装配置页面：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368061840-1c7df2d1-fe5e-442e-b2cd-76e256efa995.png)

<font style="color:rgb(51, 51, 51);">鼠标向下滚动后，找到系统-安装位置配置，点击：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368062083-b5f6361f-7eda-4b9a-8be3-b98c537db980.png)

<font style="color:rgb(51, 51, 51);">选择刚刚添加的磁盘，并点击完成：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368061995-7458f1e1-eb6e-45d6-85e6-be49042f237b.png)

<font style="color:rgb(51, 51, 51);">然后回到配置页面，这次点击《网络和主机名》：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368062056-a2ad39e3-628a-4309-a171-a9037511738d.png)

<font style="color:rgb(51, 51, 51);">在网络页面做下面的几件事情：</font>

1. <font style="color:rgb(51, 51, 51);">修改主机名为自己喜欢的主机名，不要出现中文和特殊字符，建议用localhost</font>
2. <font style="color:rgb(51, 51, 51);">点击应用</font>
3. <font style="color:rgb(51, 51, 51);">将网络连接打开</font>
4. <font style="color:rgb(51, 51, 51);">点击配置，设置详细网络信息</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368062307-c6a6e070-ef97-4971-8441-21f1f237616e.png)

<font style="color:rgb(51, 51, 51);">最好用一个截图软件，记住上图中的网络详细信息，接下来的配置要参考：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368062477-2e71139f-c693-41cc-9e5c-1ebbc1d18508.png)

<font style="color:rgb(51, 51, 51);">点击配置按钮后，我们需要把网卡地址改为静态IP，这样可以避免每次启动虚拟机IP都变化。所有配置照搬你自己截图的网络信息填写，不要照抄我的：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368063008-282e64a9-c8ff-4be1-be05-4744cf34feaa.png)

<font style="background-color:rgb(255, 245, 235);">上图中的四个信息参考之前的</font>**<font style="background-color:rgb(255, 245, 235);">以太网</font>****<font style="color:rgb(51, 51, 51);">*</font>**<font style="color:rgb(51, 51, 51);">*</font><font style="background-color:rgb(255, 245, 235);">(ens33)</font><font style="background-color:rgb(255, 245, 235);">网卡</font><font style="color:rgb(51, 51, 51);">**</font><font style="background-color:rgb(255, 245, 235);">的截图，不要照搬我的来写。</font>

<font style="color:rgb(51, 51, 51);">最后，点击完成按钮：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368062824-20349876-3385-431c-83bc-3998b24bd66e.png)

<font style="color:rgb(51, 51, 51);">回到配置界面后，点击</font>`<font style="color:rgb(51, 51, 51);background-color:rgb(243, 244, 244);">开始安装</font>`<font style="color:rgb(51, 51, 51);">：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368062673-19e62422-ddf0-42f6-9c25-9a7240205415.png)

<font style="color:rgb(51, 51, 51);">接下来需要设置root密码：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368062917-3e482495-36eb-43ed-9f7b-3894eb27da56.png)

<font style="color:rgb(51, 51, 51);">填写你要使用的root密码，然后点击完成：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368063037-b11fdb02-c823-4b84-80ea-926d978b0373.png)

<font style="color:rgb(51, 51, 51);">接下来，耐心等待安装即可。</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368063228-1b324640-901d-4f16-aa1e-c8f6f7d61acd.png)

<font style="color:rgb(51, 51, 51);">等待安装完成后，点击</font>**<font style="color:rgb(51, 51, 51);">重启</font>**<font style="color:rgb(51, 51, 51);">：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368063436-01a0ce69-289f-4ca8-a21b-4631a37fc021.png)

<font style="color:rgb(51, 51, 51);">耐心等待一段时间，不要做任何操作，虚拟机即可启动完毕：</font>

<font style="color:rgb(51, 51, 51);">输入用户名root，然后点击回车，会要求你输入密码：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368063671-ced16737-eb2a-4ea8-88e5-fdbccb271799.png)

<font style="color:rgb(51, 51, 51);">此时你要输入密码，不过需要注意的是密码是</font>**<font style="color:rgb(51, 51, 51);">隐藏</font>**<font style="color:rgb(51, 51, 51);">的，输入了也看不见。所以放心输入，完成后回车即可：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368063705-70c9386f-2d25-462f-b1ab-fef1cb468127.png)

<font style="color:rgb(51, 51, 51);">只要密码输入正确，就可以正常登录。此时可以用命令测试虚拟机网络是否畅通：</font>

ping baidu.com

<font style="color:rgb(51, 51, 51);">如果看到这样的结果代表网络畅通：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368063932-0586291e-4799-4cc9-be9f-731fda195bb1.png)

<font style="color:rgb(51, 51, 51);">默认ping命令会持续执行，按下</font>`<font style="color:rgb(51, 51, 51);background-color:rgb(243, 244, 244);">CTRL </font>`<font style="color:rgb(51, 51, 51);">+ </font>`<font style="color:rgb(51, 51, 51);background-color:rgb(243, 244, 244);">C</font>`<font style="color:rgb(51, 51, 51);">后命令即可停止。</font>

# <font style="color:rgb(51, 51, 51);">2.SSH客户端</font>
<font style="color:rgb(51, 51, 51);">在VMware界面中操作虚拟机非常不友好，所以一般推荐使用专门的SSH客户端。市面上常见的有：</font>

+ <font style="color:rgb(51, 51, 51);">Xshell：个人免费，商业收费，之前爆出过有隐藏后门。不推荐</font>
+ <font style="color:rgb(51, 51, 51);">Finshell：基础功能免费，高级功能收费，基于Java，内存占用较高（在1个G左右）。不推荐</font>
+ <font style="color:rgb(51, 51, 51);">MobarXterm：基础功能免费、高级功能收费。开源、功能强大、内存占用低（只有10m左右），但是界面不太漂亮。推荐使用</font>

## <font style="color:rgb(51, 51, 51);">2.1.安装MobarXterm</font>
<font style="color:rgb(51, 51, 51);">这里我们会选择内存占用较低的MobarXterm作为SSH客户端，其官网地址：</font>

[<font style="color:rgb(65, 131, 196);">https://mobaxterm.mobatek.net/</font>](https://mobaxterm.mobatek.net/)

<font style="color:rgb(51, 51, 51);">安装完成后界面如图所示：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368064567-e2e392e8-7984-46ed-acb4-437d5fa5b173.png)

<font style="color:rgb(51, 51, 51);">点击session按钮，进入会话管理：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368064581-4cc7bc0f-a719-4987-8a50-8042c7dd7ec1.png)

<font style="color:rgb(51, 51, 51);">在弹出的session管理页面中，按照下图填写信息并保存：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368064811-37a25b27-1e32-4f6d-ac3a-af67e918b85c.png)

<font style="color:rgb(51, 51, 51);">点击OK后会提示你是第一次连接，询问你是信任连接的服务：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368064714-cbb98e72-5b98-46f8-b12e-6784447f0caa.png)

<font style="color:rgb(51, 51, 51);">选择accept之后，会询问你是否要记住密码，选择yes：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368064903-6c313bbf-9825-4412-8b97-02d6a8f76c5a.png)

<font style="color:rgb(51, 51, 51);">紧接着需要你设置一个MobarXterm的全局密码用于做密码管理，建议设置一个与虚拟机密码不同的：</font>

<font style="color:rgb(51, 51, 51);">输入密码：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368065071-64e7747e-fec5-474e-a0d6-4e33a84e258f.png)

<font style="color:rgb(51, 51, 51);">输入成功后，就会连接成功，并进入操作界面了：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368065269-2c716f4a-3276-4baf-8544-1911ffd447c3.png)

<font style="color:rgb(51, 51, 51);">这里需要做一些基础的配置：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368065300-15ce7b9a-548f-4f9e-b1bd-8c8b41a75728.png)

## <font style="color:rgb(51, 51, 51);">2.2.配置默认编辑器</font>
<font style="color:rgb(51, 51, 51);">首先建议设置一下默认编辑器，这样我们通过MobarXterm的FTP工具打开文件时会以指定的编辑器打开，方便修改。我这里配置的是vscode：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368065564-23f31b4a-f80c-4919-b6da-0aa35d7a817c.png)

## <font style="color:rgb(51, 51, 51);">2.3.配置右键粘贴</font>
<font style="color:rgb(51, 51, 51);">复制粘贴是很常用的配置，MobarXterm默认左键选中即</font>**<font style="color:rgb(51, 51, 51);">复制</font>**<font style="color:rgb(51, 51, 51);">，但是需要配置右键点击为</font>**<font style="color:rgb(51, 51, 51);">粘贴：</font>**

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368065720-ddf3e949-4a00-4c4b-b221-a2ae2e222658.png)

<font style="color:rgb(51, 51, 51);">这样，复制和粘贴可以全部通过鼠标操作，无需按键。</font>

## <font style="color:rgb(51, 51, 51);">2.4.SSH配置</font>
<font style="color:rgb(51, 51, 51);">接下来还有几个ssh配置：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368066253-950a72a7-6599-45ce-8d51-b44acd2775f4.png)

<font style="color:rgb(51, 51, 51);">分别是：</font>

+ <font style="color:rgb(51, 51, 51);">默认的登录用户</font>
+ <font style="color:rgb(51, 51, 51);">ssh保持连接</font>
+ <font style="color:rgb(51, 51, 51);">取消连接成功后的欢迎banner</font>

## <font style="color:rgb(51, 51, 51);">2.5.关闭X-Server服务</font>
<font style="color:rgb(51, 51, 51);">大多数情况下，我们没有x-server的需求，因此可以选择不要自启动：</font>

![](https://cdn.nlark.com/yuque/0/2025/png/61120525/1766368065901-2ce23a91-ffdf-4579-8a40-ebea51fddfae.png)

  
 

