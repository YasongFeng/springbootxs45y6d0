<template>
	<div>
		<div class="login-container" :style="{'backgroundImage': indexBgUrl?`url(${$base.url + indexBgUrl})`:''}">
			<el-form class="login_form animate__animated animate__">
				<div class="login_form2">
					<div class="title-container">互联网爱心扶贫助农平台登录</div>
					<div v-if="loginType==1" class="list-item">
						<input placeholder="请输入账号：" name="username" type="text" v-model="rulesForm.username">
					</div>
					<div v-if="loginType==4" class="list-item">
						<input placeholder="请输入手机号" name="phone" type="text" v-model="phone">
					</div>
					<div class="list-code" v-if="loginType==4">
						<input placeholder="请输入手机验证码" name="code" type="text" v-model="phonecode">
						<div v-if="isEndFlag" class="getCodeBt" @click="phoneClick">
							发送验证码
						</div>
						<div v-if="!isEndFlag" class="getCodeBt">
							{{emailText}}
						</div>
					</div>
					<div class="list-item select" v-if="phoneroles.length>1&&loginType==4">
						<el-select v-model="rulesForm.role" placeholder="请选择角色：">
							<el-option v-if="item.role!='users'" v-for="item in phoneroles" :key="item.roleName" :label="item.roleName" :value="item.roleName" />
						</el-select>
					</div>
					<div v-if="loginType==1" class="list-item">
						<div class="password-box">
							<input placeholder="请输入密码：" name="password" :type="showPassword?'text':'password'" v-model="rulesForm.password">
							<span class="icon iconfont" :class="showPassword?'icon-liulan13':'icon-liulan17'" @click="showPassword=!showPassword"></span>
						</div>
					</div>

					<div class="list-item select" v-if="roles.length>1&&loginType<=2">
						<el-select v-model="rulesForm.role" placeholder="请选择角色：">
							<el-option v-if="loginType==1||(loginType==2&&item.role!='users')" v-for="item in roles" :key="item.roleName" :label="item.roleName" :value="item.roleName" />
						</el-select>
					</div>

		
					<div class="login-btn">
						<div class="login-btn1">
							<el-button v-if="loginType==1||loginType==3||loginType==4" type="primary" @click="login()" class="loginInBt">登录</el-button>
						</div>
						<div class="login-btn2">
							<el-button type="primary" @click="register('dianpu')" class="register">
								店铺注册							</el-button>
						</div>
						<div class="login-btn3">
							<el-button v-if="loginType==1" @click="loginType=4;rulesForm.role=''" type="primary" class="forget">手机号登录</el-button>
							<el-button v-if="loginType==2||loginType==3||loginType==4" @click="changePasswordLogin" type="primary" class="forget">账号密码登录</el-button>
						</div>
					</div>
				</div>
				<div class="idea-box1">欢迎登录</div>
			</el-form>
		</div>
	</div>
</template>
<script>
	import 'animate.css'
	import menu from "@/utils/menu";
	export default {
		data() {
			return {
				verifyCheck2: false,
				flag: false,
				baseUrl:this.$base.url,
				loginType: 1,
				rulesForm: {
					username: "",
					password: "",
					role: "",
				},
				phone: '',
				phonecode: '',
				phoneroles: [
					{
						tableName: 'dianpu',
						roleName: '店铺'
					},
				],
				// 倒计时时间
				count: 60,
				// 倒计时定时器
				inter: null,
				// 倒计时是否结束
				isEndFlag: true,
				menus: [],
				roles: [],
				tableName: "",
				showPassword: false,
				indexBgUrl: '',
			};
		},
		mounted() {
			let menus = menu.list();
			this.menus = menus;

			for (let i = 0; i < this.menus.length; i++) {
				if (this.menus[i].hasBackLogin=='是') {
					this.roles.push(this.menus[i])
				}
			}

		},
		created() {
			this.$http.get('config/info?name=bLoginBackgroundImg',).then(rs=>{this.indexBgUrl = rs.data.data?rs.data.data.value:''})
		},
		destroyed() {
		},
		components: {
		},
		computed: {
			emailText: function() {
				var time = this.count;
				if (null != time && "" != time) {
					time = parseInt(time) + "秒后重发";
				}
				return time;
			}
		},
		methods: {
			phoneClick() {
				if(!this.phone){
					this.$message.error(`手机号码不能为空`);
					return
				}
				if(this.phone&&(!this.$validate.isMobile(this.phone))){
					this.$message.error(`请输入正确的手机格式`);
					return
				}
				if(this.phoneroles.length>1) {
					if (!this.rulesForm.role) {
						this.$message.error("请选择角色");
						return;
					}
				
					for (let i = 0; i < this.phoneroles.length; i++) {
						if (this.phoneroles[i].roleName == this.rulesForm.role) {
							this.tableName = this.phoneroles[i].tableName;
						}
					}
				} else {
					this.tableName = this.phoneroles[0].tableName;
					this.rulesForm.role = this.phoneroles[0].roleName;
				}
				var _this = this;
				this.$http({
					url: `${this.tableName}/sendsms/login?mobile=`+this.phone,
					method: "get",
					params: {}
				}).then(({ data }) => {
					if (data && data.code === 0) {
						this.isEndFlag = false;
						this.inter = window.setInterval(function() {
							_this.count = _this.count - 1;
							if (_this.count <= 0) {
								window.clearInterval(_this.inter);
								_this.isEndFlag = true;
								_this.count=60;
							}
						}, 1000);
						this.$message.success(`发送成功`);
					} else {
						this.$message.error(data.msg)
					}
				});
			},

			//注册
			register(tableName){
				this.$storage.set("loginTable", tableName);
				this.$router.push({path:'/register',query:{pageFlag:'register'}})
			},
			// 登陆
			login() {
				if(this.loginType==1) {

					if (!this.rulesForm.username) {
						this.$message.error("请输入用户名");
						return;
					}
					if (!this.rulesForm.password) {
						this.$message.error("请输入密码");
						return;
					}
					if(this.roles.length>1) {
						if (!this.rulesForm.role) {
							this.$message.error("请选择角色");
							return;
						}
					
						for (let i = 0; i < this.roles.length; i++) {
							if (this.roles[i].roleName == this.rulesForm.role) {
								this.tableName = this.roles[i].tableName;
							}
						}
					} else {
						this.tableName = this.roles[0].tableName;
						this.rulesForm.role = this.roles[0].roleName;
					}
				}
				if(this.loginType==4) {
					if (!this.phone) {
						this.$message.error("请输入手机号");
						return;
					}
					if (!this.phonecode) {
						this.$message.error("请输入手机验证码");
						return;
					}
					if(this.phoneroles.length>1) {
						if (!this.rulesForm.role) {
							this.$message.error("请选择角色");
							return;
						}
					
						for (let i = 0; i < this.phoneroles.length; i++) {
							if (this.phoneroles[i].roleName == this.rulesForm.role) {
								this.tableName = this.phoneroles[i].tableName;
							}
						}
					} else {
						this.tableName = this.phoneroles[0].tableName;
						this.rulesForm.role = this.phoneroles[0].roleName;
					}
				}
		
				this.loginPost()
			},
			loginPost() {
				if(this.loginType==4) {
					this.phoneLogin()
					return false
				}
				this.$http({
					url: `${this.tableName}/login?username=${this.rulesForm.username}&password=${this.rulesForm.password}`,
					method: "post"
				}).then(({ data }) => {
					if (data && data.code === 0) {
						this.$storage.set("Token", data.token);
						this.$storage.set("role", this.rulesForm.role);
						this.$storage.set("sessionTable", this.tableName);
						this.$storage.set("adminName", this.rulesForm.username);
						this.$nextTick(()=>{
							this.$http({
								url: this.tableName + '/session',
								method: "get"
							}).then(({
								data
							}) => {
								if (data && data.code === 0) {
									if(this.tableName == 'dianpu') {
										this.$storage.set('headportrait',data.data.touxiang)
									}
									if(this.tableName == 'yonghu') {
										this.$storage.set('headportrait',data.data.touxiang)
									}
									if(this.tableName == 'users') {
										this.$storage.set('headportrait',data.data.image)
									}
									this.$storage.set('userForm',JSON.stringify(data.data))
									this.$storage.set('userid',data.data.id);
								} else {
									let message = this.$message
									message.error(data.msg);
								}
								this.$router.replace({ path: "/" });
							});
						})
					}
					else {
						this.$message.error(data.msg);
					}
				});
			},
			phoneLogin() {
				this.$http({
					url: `${this.tableName}/sms/login?mobile=${this.phone}&&smscode=${this.phonecode}`,
					method: "post"
				}).then(({data}) => {
					if(data && data.code === 0) {

						this.$storage.set("Token", data.token);
						this.$storage.set("role", this.rulesForm.role);
						this.$storage.set("sessionTable", this.tableName);
						this.$storage.set("adminName", data.username);
						this.$nextTick(()=>{
							this.$http({
								url: this.tableName + '/session',
								method: "get"
							}).then(({
								data
							}) => {
								if (data && data.code === 0) {
									if(this.tableName == 'dianpu') {
										this.$storage.set('headportrait',data.data.touxiang)
									}
									if(this.tableName == 'yonghu') {
										this.$storage.set('headportrait',data.data.touxiang)
									}
									if(this.tableName == 'users') {
										this.$storage.set('headportrait',data.data.image)
									}
									this.$storage.set('userForm',JSON.stringify(data.data))
									this.$storage.set('userid',data.data.id);
								} else {
									let message = this.$message
									message.error(data.msg);
								}
								this.$router.replace({ path: "/" });
							});
						})
					}
					else {
						this.$message.error(data.msg);
					}
				});
			},
			changePasswordLogin() {
				this.loginType = 1
				this.ruleForm.role = ''
			},
		}
	}
</script>

<style lang="scss" scoped>
.login-container {
	min-height: 100vh;
	position: relative;
	background-repeat: no-repeat;
	background-position: center center;
	background-size: cover;
	background: url(http://codegen.caihongy.cn/20250927/aedce116b1b74198ac51c2e94f88fe1c.jpg);
	background-repeat: no-repeat;
	background-size: cover !important;
	background: url(http://codegen.caihongy.cn/20250927/aedce116b1b74198ac51c2e94f88fe1c.jpg);
	display: flex;
	width: 100%;
	min-height: 100vh;
	border-color: #fff;
	border-width: 60px 0;
	justify-content: center;
	align-items: center;
	background-position: center bottom;
	border-style: solid;

	.login_form {
		border-radius: 0;
		padding: 60px;
		z-index: 1;
		flex-direction: column;
		background: none;
		display: flex;
		width: 100%;
		align-items: flex-end;
		flex-wrap: wrap;
		height: auto;
		.login_form2 {
			padding: 15px 30px 0 30px;
			margin: 0  150px 0 0;
			background: #FFFFFF;
			display: flex;
			width: 500px;
			flex-wrap: wrap;
		}
		.title-container {
			padding: 0 20px;
			margin: 0 auto;
			color: #212D3F;
			font-weight: 600;
			font-size: 24px;
			line-height: 60px;
			text-shadow: none;
			top: 0;
			left: 0;
			background: none;
			width: 100%;
			position: absolute;
			text-align: center;
		}
		.list-item {
			border: 1px solid #DADFE6;
			border-radius: 5px;
			padding: 0;
			box-shadow:  inset 0px 3px 6px 1px rgba(0,0,0,0.16);
			margin: 15px 0;
			background: #fff;
			display: flex;
			width: 100%;
			align-items: center;
			input {
				border-radius: 0px;
				padding: 0 10px;
				color: #333;
				background: none;
				flex: 1;
				width: 100%;
				font-size: 16px;
				border-color: #d1d1d1;
				border-width: 0 0 0px;
				border-style: solid;
				height: 50px;
			}
			input:focus {
				border-radius: 0px;
				padding: 0 10px;
				color: #333;
				background: none;
				flex: 1;
				width: 100%;
				font-size: 16px;
				border-color: #d1d1d1;
				border-width: 0 0 0px;
				border-style: solid;
				height: 50px;
			}
			.password-box {
				flex: 1;
				display: flex;
				width: 100%;
				position: relative;
				align-items: center;
				input {
					border-radius: 0px;
					padding: 0 10px;
					color: #333;
					background: none;
					flex: 1;
					width: 100%;
					font-size: 16px;
					border-color: #d1d1d1;
					border-width: 0 0 0px;
					border-style: solid;
					height: 50px;
				}
				input:focus {
					border-radius: 0px;
					padding: 0 10px;
					color: #333;
					background: none;
					flex: 1;
					width: 100%;
					font-size: 16px;
					border-color: #d1d1d1;
					border-width: 0 0 0px;
					border-style: solid;
					height: 50px;
				}
				.iconfont {
					cursor: pointer;
					z-index: 1;
					color: #000;
					top: 0;
					font-size: 16px;
					line-height: 44px;
					position: absolute;
					right: 5px;
				}
			}
			input::placeholder {
				color: #C3C7CC;
				font-size: 16px;
			}
			/deep/ .el-select {
				flex: 1;
				width: 100%;
			}
			/deep/ .el-select .el-input__inner {
				border: 0;
				border-radius: 0px 0 0 0px;
				padding: 0 10px;
				outline: none;
				color: #333;
				background: none;
				width: calc(100% - 90px);
				font-size: 16px;
				height: 50px;
			}
			/deep/ .el-select .is-focus .el-input__inner {
				border: 0;
				border-radius: 0px 0 0 0px;
				padding: 0 10px;
				outline: none;
				color: #333;
				background: none;
				width: calc(100% - 90px);
				font-size: 16px;
				height: 50px;
			}
			/deep/ .el-select .el-input__inner::placeholder{
				color: #C3C7CC;
				font-size: 16px;
			}
		}
		.list-code {
			border: 1px solid #DADFE6;
			border-radius: 5px;
			padding: 0;
			box-shadow:  inset 0px 3px 6px 1px rgba(0,0,0,0.16);
			margin: 15px 0;
			background: #fff;
			display: flex;
			width: 100%;
			align-items: center;
			position: relative;
			input {
				border: 0;
				border-radius: 0px 0 0 0px;
				padding: 0 10px;
				outline: none;
				color: #333;
				background: none;
				width: calc(100% - 90px);
				font-size: 16px;
				height: 50px;
			}
			input:focus {
				border-radius: 0px 0 0 0px;
				padding: 0 10px;
				outline: none;
				color: #333;
				background: none;
				width: calc(100% - 90px);
				font-size: 16px;
				border-width: 0;
				height: 50px;
			}
			input::placeholder {
				color: #666;
				font-size: 16px;
			}
			.getCodeBt {
				cursor: pointer;
				display: flex;
				border-color: #d1d1d1;
				right: 0;
				border-radius: 0;
				background: #10C17C;
				width: 136px;
				justify-content: center;
				border-width: 0;
				align-items: center;
				position: absolute;
				border-style: solid;
				height: 60px;
			}
		}
		.login-btn {
			margin: 20px auto;
			display: flex;
			width: 100%;
			justify-content: center;
			align-items: center;
			flex-wrap: wrap;
			.login-btn1 {
				width: 100%;
				order: 1;
			}
			.login-btn2 {
				z-index: 9;
				background: none;
				display: flex;
				width: 100%;
				align-items: center;
			}
			.login-btn3 {
				z-index: 1;
				width: 100%;
				text-align: right;
			}
			.loginInBt {
				border: 0;
				cursor: pointer;
				border-radius: 24px;
				padding: 0 24px;
				margin: 0 0 20px;
				outline: none;
				color: #fff;
				background: #10C17C;
				font-weight: bold;
				width: 100%;
				font-size: 16px;
				height: 47px;
			}
			.loginInBt:hover {
				opacity: 0.8;
			}
			.register {
				border: 0px solid #333;
				cursor: pointer;
				border-radius: 0px;
				padding: 10px;
				outline: none;
				margin: 5px 0;
				color: #10C17C;
				background: none;
				text-decoration: underline;
				width: auto;
				font-size: 16px;
			}
			.register:hover {
				opacity: 0.8;
			}
			.forget {
				border: 0;
				cursor: pointer;
				border-radius: 0px;
				padding: 0 10px;
				margin: 0 0 15px 5px;
				outline: none;
				color: #8B2121;
				background: none;
				width: auto;
				font-size: 15px;
			}
			.forget:hover {
				opacity: 0.8;
			}
		}
	}
	.idea-box1 {
		margin: 0  150px 0 0;
		background: #F1D36D;
		font-weight: 600;
		width: 500px;
		font-size: 24px;
		line-height: 92px;
		text-align: center;
		height: 92px;
		order: -2;
	}
}

</style>
