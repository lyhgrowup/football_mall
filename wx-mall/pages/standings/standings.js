const util = require('../../utils/util.js')
const api = require('../../config/api.js')

const TEAM_NAME_ZH = {
  Argentina: '阿根廷',
  France: '法国',
  Croatia: '克罗地亚',
  Morocco: '摩洛哥',
  Netherlands: '荷兰',
  Brazil: '巴西',
  England: '英格兰',
  Portugal: '葡萄牙',
  Spain: '西班牙',
  Germany: '德国',
  Belgium: '比利时',
  Uruguay: '乌拉圭',
  Switzerland: '瑞士',
  Serbia: '塞尔维亚',
  Cameroon: '喀麦隆',
  Ghana: '加纳',
  Senegal: '塞内加尔',
  Ecuador: '厄瓜多尔',
  Qatar: '卡塔尔',
  'Saudi Arabia': '沙特阿拉伯',
  Poland: '波兰',
  Mexico: '墨西哥',
  Denmark: '丹麦',
  Tunisia: '突尼斯',
  Australia: '澳大利亚',
  Japan: '日本',
  'Costa Rica': '哥斯达黎加',
  Canada: '加拿大',
  'United States': '美国',
  USA: '美国',
  Wales: '威尔士',
  Iran: '伊朗',
  'South Korea': '韩国'
}

const LEAGUE_NAME_ZH = {
  'World Cup': '世界杯',
  'Premier League': '英超',
  'UEFA Champions League': '欧冠',
  'La Liga': '西甲'
}

Page({
  data: {
    leagues: [
      { name: '世界杯', league: 1, season: 2022 },
      { name: '英超', league: 39, season: 2025 },
      { name: '欧冠', league: 2, season: 2025 },
      { name: '西甲', league: 140, season: 2025 }
    ],
    activeIndex: 0,
    tableRows: [],
    leagueName: '',
    country: '',
    season: '',
    source: '',
    updatedAtText: '',
    errorMessage: '',
    loading: false,
    timer: null
  },

  onLoad() {
    this.loadStandings()
  },

  onShow() {
    this.startAutoRefresh()
  },

  onHide() {
    this.stopAutoRefresh()
  },

  onUnload() {
    this.stopAutoRefresh()
  },

  onPullDownRefresh() {
    this.loadStandings(function () {
      wx.stopPullDownRefresh()
    })
  },

  chooseLeague(e) {
    const index = Number(e.currentTarget.dataset.index)
    this.setData({
      activeIndex: index,
      tableRows: [],
      errorMessage: ''
    })
    this.loadStandings()
  },

  loadStandings(done) {
    const that = this
    const current = this.data.leagues[this.data.activeIndex]
    this.setData({
      loading: true,
      errorMessage: ''
    })

    util.request(api.TeamStandings, {
      league: current.league,
      season: current.season
    }).then(function (res) {
      if (res.errno === 0 && res.data) {
        const rows = that.translateRows(res.data.rows || [])
        that.setData({
          tableRows: rows,
          leagueName: that.translateLeagueName(res.data.leagueName || current.name),
          country: that.translateCountry(res.data.country || ''),
          season: res.data.season || current.season,
          source: res.data.source || 'API-FOOTBALL',
          updatedAtText: that.formatUpdateTime(res.data.updatedAt),
          loading: false
        })
      } else {
        that.setData({
          loading: false,
          errorMessage: res.errmsg || '实时积分暂时获取失败'
        })
      }
      if (done) {
        done()
      }
    }).catch(function () {
      wx.hideLoading()
      that.setData({
        loading: false,
        errorMessage: '后端接口暂时不可用，请确认 Java 后端已重启并配置 football.api.key'
      })
      if (done) {
        done()
      }
    })
  },

  startAutoRefresh() {
    this.stopAutoRefresh()
    const that = this
    const timer = setInterval(function () {
      that.loadStandings()
    }, 30000)
    this.setData({
      timer: timer
    })
  },

  stopAutoRefresh() {
    if (this.data.timer) {
      clearInterval(this.data.timer)
      this.setData({
        timer: null
      })
    }
  },

  formatUpdateTime(timestamp) {
    const date = timestamp ? new Date(Number(timestamp)) : new Date()
    const pad = function (num) {
      return num < 10 ? '0' + num : String(num)
    }
    return date.getFullYear() + '-' + pad(date.getMonth() + 1) + '-' + pad(date.getDate()) +
      ' ' + pad(date.getHours()) + ':' + pad(date.getMinutes()) + ':' + pad(date.getSeconds())
  },

  translateRows(rows) {
    return rows.map(function (row) {
      const zhName = TEAM_NAME_ZH[row.teamName] || row.teamName
      return Object.assign({}, row, {
        teamName: zhName,
        originalTeamName: row.teamName
      })
    })
  },

  translateLeagueName(name) {
    return LEAGUE_NAME_ZH[name] || name
  },

  translateCountry(country) {
    if (country === 'World') {
      return '世界'
    }
    if (country === 'England') {
      return '英格兰'
    }
    if (country === 'Spain') {
      return '西班牙'
    }
    if (country === 'Europe') {
      return '欧洲'
    }
    return country
  }
})
