import VueRouter from 'vue-router'
//引入组件
import Index from '../pages'
import Home from '../pages/home/home'
import Login from '../pages/login/login'
import Register from '../pages/register/register'
import Center from '../pages/center/center'
import Storeup from '../pages/storeup/list'
import AddrList from '../pages/shop-address/list'
import AddrAdd from '../pages/shop-address/addOrUpdate'
import Order from '../pages/shop-order/list'
import OrderConfirm from '../pages/shop-order/confirm'
import Cart from '../pages/shop-cart/list'
import payList from '../pages/pay'

import dianpuList from '../pages/dianpu/list'
import dianpuDetail from '../pages/dianpu/detail'
import dianpuAdd from '../pages/dianpu/add'
import yonghuList from '../pages/yonghu/list'
import yonghuDetail from '../pages/yonghu/detail'
import yonghuAdd from '../pages/yonghu/add'
import nongchanpinfenleiList from '../pages/nongchanpinfenlei/list'
import nongchanpinfenleiDetail from '../pages/nongchanpinfenlei/detail'
import nongchanpinfenleiAdd from '../pages/nongchanpinfenlei/add'
import nongchanpinList from '../pages/nongchanpin/list'
import nongchanpinDetail from '../pages/nongchanpin/detail'
import nongchanpinAdd from '../pages/nongchanpin/add'
import News from '../pages/news/news-list'
import NewsDetail from '../pages/news/news-detail'
import chatmessageList from '../pages/chatmessage/list'
import chatmessageDetail from '../pages/chatmessage/detail'
import chatmessageAdd from '../pages/chatmessage/add'
import friendList from '../pages/friend/list'
import friendDetail from '../pages/friend/detail'
import friendAdd from '../pages/friend/add'
import chargerecordList from '../pages/chargerecord/list'
import chargerecordDetail from '../pages/chargerecord/detail'
import chargerecordAdd from '../pages/chargerecord/add'
import smsregistercodeList from '../pages/smsregistercode/list'
import smsregistercodeDetail from '../pages/smsregistercode/detail'
import smsregistercodeAdd from '../pages/smsregistercode/add'
import discussnongchanpinList from '../pages/discussnongchanpin/list'
import discussnongchanpinDetail from '../pages/discussnongchanpin/detail'
import discussnongchanpinAdd from '../pages/discussnongchanpin/add'

const originalPush = VueRouter.prototype.push
VueRouter.prototype.push = function push(location) {
	return originalPush.call(this, location).catch(err => err)
}

//配置路由
export default new VueRouter({
	routes:[
		{
      path: '/',
      redirect: '/index/home'
    },
		{
			path: '/index',
			component: Index,
			children:[
				{
					path: 'home',
					component: Home
				},
				{
					path: 'center',
					component: Center,
				},
				{
					path: 'pay',
					component: payList,
				},
				{
					path: 'storeup',
					component: Storeup
				},
                {
                    path: 'shop-address/list',
                    component: AddrList
                },
                {
                    path: 'shop-address/addOrUpdate',
                    component: AddrAdd
                },
				{
					path: 'shop-order/order',
					component: Order
				},
				{
					path: 'cart',
					component: Cart
				},
				{
					path: 'shop-order/orderConfirm',
					component: OrderConfirm
				},
				{
					path: 'dianpu',
					component: dianpuList
				},
				{
					path: 'dianpuDetail',
					component: dianpuDetail
				},
				{
					path: 'dianpuAdd',
					component: dianpuAdd
				},
				{
					path: 'yonghu',
					component: yonghuList
				},
				{
					path: 'yonghuDetail',
					component: yonghuDetail
				},
				{
					path: 'yonghuAdd',
					component: yonghuAdd
				},
				{
					path: 'nongchanpinfenlei',
					component: nongchanpinfenleiList
				},
				{
					path: 'nongchanpinfenleiDetail',
					component: nongchanpinfenleiDetail
				},
				{
					path: 'nongchanpinfenleiAdd',
					component: nongchanpinfenleiAdd
				},
				{
					path: 'nongchanpin',
					component: nongchanpinList
				},
				{
					path: 'nongchanpinDetail',
					component: nongchanpinDetail
				},
				{
					path: 'nongchanpinAdd',
					component: nongchanpinAdd
				},
				{
					path: 'news',
					component: News
				},
				{
					path: 'newsDetail',
					component: NewsDetail
				},
				{
					path: 'chatmessage',
					component: chatmessageList
				},
				{
					path: 'chatmessageDetail',
					component: chatmessageDetail
				},
				{
					path: 'chatmessageAdd',
					component: chatmessageAdd
				},
				{
					path: 'friend',
					component: friendList
				},
				{
					path: 'friendDetail',
					component: friendDetail
				},
				{
					path: 'friendAdd',
					component: friendAdd
				},
				{
					path: 'chargerecord',
					component: chargerecordList
				},
				{
					path: 'chargerecordDetail',
					component: chargerecordDetail
				},
				{
					path: 'chargerecordAdd',
					component: chargerecordAdd
				},
				{
					path: 'smsregistercode',
					component: smsregistercodeList
				},
				{
					path: 'smsregistercodeDetail',
					component: smsregistercodeDetail
				},
				{
					path: 'smsregistercodeAdd',
					component: smsregistercodeAdd
				},
				{
					path: 'discussnongchanpin',
					component: discussnongchanpinList
				},
				{
					path: 'discussnongchanpinDetail',
					component: discussnongchanpinDetail
				},
				{
					path: 'discussnongchanpinAdd',
					component: discussnongchanpinAdd
				},
			]
		},
		{
			path: '/login',
			component: Login
		},
		{
			path: '/register',
			component: Register
		},
	]
})
