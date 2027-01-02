import { defineConfig } from 'vitepress'
const repo = 'https://github.com/floruit-ex/SmartIsland_CN'
export default defineConfig({
  base: '/SmartIsland_CN/', lang:'zh-CN', title:'Smart Island CN',
  description:'Android 灵动岛中文版的安装、手势、平板横屏和通知设置指南。',
  lastUpdated:true, cleanUrls:false, head:[['link',{rel:'icon',href:'/SmartIsland_CN/mark.svg'}]],
  themeConfig:{
    logo:'/mark.svg',
    nav:[{text:'快速开始',link:'/guide/start',activeMatch:'/guide/'},{text:'关于',link:'/about'},{text:'下载',items:[{text:'正式版本',link:repo+'/releases'},{text:'测试构建',link:repo+'/actions/workflows/build.yml'}]}],
    socialLinks:[{icon:'github',link:repo}],
    sidebar:[
      {text:'快速开始',collapsed:false,items:[{text:'安装与首次运行',link:'/guide/start'},{text:'权限怎么选',link:'/guide/permissions'}]},
      {text:'日常使用',collapsed:false,items:[{text:'手势操作',link:'/guide/gestures'},{text:'通知与隐私',link:'/guide/notifications'},{text:'横屏和讯飞平板',link:'/guide/tablet'}]},
      {text:'进阶',collapsed:false,items:[{text:'Root 设备工具',link:'/guide/root'},{text:'常见问题',link:'/guide/faq'},{text:'关于项目',link:'/about'}]}
    ],
    search:{ provider:'local',options:{translations:{button:{buttonText:'搜索文档',buttonAriaLabel:'搜索文档'},modal:{noResultsText:'没有匹配的内容',resetButtonTitle:'清除搜索',displayDetails:'显示详情',backButtonTitle:'返回',footer:{selectText:'打开',navigateText:'切换',closeText:'关闭'}}}}},
    editLink:{pattern:repo+'/edit/master/site/docs/:path',text:'在 GitHub 上编辑本页'},
    outline:{label:'本页目录',level:[2,3]},docFooter:{prev:'上一篇',next:'下一篇'},lastUpdated:{text:'更新于'},
    returnToTopLabel:'回到顶部',sidebarMenuLabel:'目录',darkModeSwitchLabel:'外观',lightModeSwitchTitle:'切换浅色',darkModeSwitchTitle:'切换深色',skipToContentLabel:'跳到正文',
    footer:{message:'基于 SmartIsland · GNU GPL v3',copyright:'原作者 Animesh Gupta · 中文版维护 floruit-ex'}
  }
})
