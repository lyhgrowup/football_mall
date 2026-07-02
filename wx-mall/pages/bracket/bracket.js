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

Page({
  data: {
    rounds: [],
    title: '世界杯淘汰赛',
    updatedAtText: '',
    source: '',
    errorMessage: '',
    loading: false
  },

  onLoad() {
    this.loadBracket()
  },

  onPullDownRefresh() {
    this.loadBracket(function () {
      wx.stopPullDownRefresh()
    })
  },

  loadBracket(done) {
    const that = this
    this.setData({
      loading: true,
      errorMessage: ''
    })

    util.request(api.TeamKnockout, {
      league: 1,
      season: 2022
    }).then(function (res) {
      if (res.errno === 0 && res.data) {
        const apiRounds = res.data.rounds || []
        const rounds = apiRounds.map(function (round) {
          return {
            title: round.title,
            originalTitle: round.originalTitle,
            matches: that.translateMatches(round.matches || []),
            expanded: false
          }
        })
        const totalMatches = rounds.reduce(function (total, round) {
          return total + round.matches.length
        }, 0)
        const lastIndex = rounds.length - 1
        if (lastIndex >= 0) {
          rounds[lastIndex].expanded = true
        }
        that.setData({
          rounds: totalMatches > 0 ? rounds : [],
          title: res.data.title || '2022世界杯进程',
          source: res.data.source || 'API-FOOTBALL',
          updatedAtText: that.formatUpdateTime(res.data.updatedAt),
          loading: false,
          errorMessage: totalMatches > 0 ? '' : 'API-FOOTBALL 暂未返回 2022 世界杯赛程真实数据'
        })
      } else {
        that.setData({
          loading: false,
          errorMessage: res.errmsg || '淘汰赛数据暂时获取失败'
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

  toggleRound(e) {
    const index = Number(e.currentTarget.dataset.index)
    const rounds = this.data.rounds || []
    if (!rounds[index]) {
      return
    }
    rounds[index].expanded = !rounds[index].expanded
    this.setData({
      rounds: rounds
    })
  },

  translateMatches(matches) {
    return matches.map(function (match) {
      const homeName = TEAM_NAME_ZH[match.homeName] || match.homeName
      const awayName = TEAM_NAME_ZH[match.awayName] || match.awayName
      const winnerName = TEAM_NAME_ZH[match.winnerName] || match.winnerName
      return Object.assign({}, match, {
        homeName: homeName,
        awayName: awayName,
        winnerName: winnerName,
        homeWinner: winnerName && winnerName === homeName,
        awayWinner: winnerName && winnerName === awayName
      })
    })
  },

  formatUpdateTime(timestamp) {
    const date = timestamp ? new Date(Number(timestamp)) : new Date()
    const pad = function (num) {
      return num < 10 ? '0' + num : String(num)
    }
    return date.getFullYear() + '-' + pad(date.getMonth() + 1) + '-' + pad(date.getDate()) +
      ' ' + pad(date.getHours()) + ':' + pad(date.getMinutes()) + ':' + pad(date.getSeconds())
  }
})
