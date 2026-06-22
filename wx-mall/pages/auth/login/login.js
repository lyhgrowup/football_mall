var api = require('../../../config/api.js');
var util = require('../../../utils/util.js');
var app = getApp();
Page({
  data: {
    mobile: '',
    password: '',
    code: '',
    loginErrorCount: 0,
    countdown: 0
  },
  onLoad: function (options) {
    // 页面初始化 options为页面跳转所带来的参数
    // 页面渲染完成

  },
  onReady: function () {

  },
  onShow: function () {
    // 页面显示
  },
  onHide: function () {
    // 页面隐藏

  },
  onUnload: function () {
    // 页面关闭

  },
  startLogin: function () {
    var that = this;

    if (that.data.code.length !== 6 || !/^1\d{10}$/.test(that.data.mobile)) {
      wx.showModal({
        title: '错误信息',
        content: '请输入用户名和密码',
        showCancel: false
      });
      return false;
    }

    wx.request({
      url: api.LoginBySms,
      data: {
        mobile: that.data.mobile,
        code: that.data.code
      },
      method: 'POST',
      header: {
        'content-type': 'application/x-www-form-urlencoded'
      },
      success: function (res) {
        if(res.data.code === 0 && res.data.token){
          that.setData({
            'loginErrorCount': 0
          });
          wx.setStorage({
            key:"token",
            data: res.data.token,
            success: function(){
              var userInfo = { nickname: that.data.mobile, userName: that.data.mobile, mobile: that.data.mobile, avatar: '/static/images/defaultAvatar.png' };
              wx.setStorageSync('userInfo', userInfo);
              app.globalData.token = res.data.token;
              app.globalData.userInfo = userInfo;
              wx.switchTab({
                url: '/pages/ucenter/index/index'
              });
            }
          });
        } else {
          wx.showToast({
            title: res.data.msg || '手机号或密码错误',
            icon: 'none'
          });
        }
      }
    });
  },
  sendCode: function () {
    var that = this;
    if (!/^1\d{10}$/.test(that.data.mobile)) {
      wx.showToast({ title: '请输入正确的手机号', icon: 'none' });
      return;
    }
    wx.request({
      url: api.LoginSmsCode,
      data: { mobile: that.data.mobile },
      method: 'POST',
      header: { 'content-type': 'application/x-www-form-urlencoded' },
      success: function (res) {
        if (res.data.code === 0) {
          wx.showToast({ title: '验证码已发送', icon: 'success' });
          that.startCountdown();
        } else {
          wx.showToast({ title: res.data.msg || '验证码发送失败', icon: 'none' });
        }
      },
      fail: function () {
        wx.showToast({ title: '网络异常，请稍后重试', icon: 'none' });
      }
    });
  },
  startCountdown: function () {
    var remaining = 60;
    this.setData({ countdown: remaining });
    var timer = setInterval(() => {
      remaining -= 1;
      this.setData({ countdown: remaining });
      if (remaining <= 0) clearInterval(timer);
    }, 1000);
  },
  bindMobileInput: function (e) {

    this.setData({
      mobile: e.detail.value.replace(/\s/g, '')
    });
  },
  bindPasswordInput: function (e) {

    this.setData({
      password: e.detail.value
    });
  },
  bindCodeInput: function (e) {

    this.setData({
      code: e.detail.value
    });
  },
  clearInput: function (e) {
    switch (e.currentTarget.id) {
      case 'clear-mobile':
        this.setData({
          mobile: ''
        });
        break;
      case 'clear-password':
        this.setData({
          password: ''
        });
        break;
      case 'clear-code':
        this.setData({
          code: ''
        });
        break;
    }
  }
})
