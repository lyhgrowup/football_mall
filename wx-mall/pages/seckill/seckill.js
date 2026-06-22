const util = require('../../utils/util.js');
const api = require('../../config/api.js');
Page({
  data: { activities: [] },
  onLoad() { this.loadActivities(); },
  onPullDownRefresh() { this.loadActivities(); },
  loadActivities() {
    util.request(api.SeckillList).then(res => {
      if (res.errno === 0) this.setData({ activities: res.data || [] });
      wx.stopPullDownRefresh();
    });
  },
  purchase(e) {
    const id = e.currentTarget.dataset.id;
    util.request(api.SeckillSubmit, { activityId: id }).then(res => {
      wx.showToast({ title: res.errno === 0 ? '抢购成功' : res.errmsg, icon: res.errno === 0 ? 'success' : 'none' });
      if (res.errno === 0) this.loadActivities();
    });
  }
});
