const util = require('../../utils/util.js')
const api = require('../../config/api.js')

const fallbackTeams = [
  { name: '阿根廷', shortName: 'ARG', slogan: '蓝白军团，冠军信仰', primaryColor: '#75aadb', secondaryColor: '#ffffff', accentColor: '#f6c343', stars: '★★★', pattern: 'sky' },
  { name: '巴西', shortName: 'BRA', slogan: '桑巴足球，五星荣耀', primaryColor: '#f7d117', secondaryColor: '#169b62', accentColor: '#244aa5', stars: '★★★★★', pattern: 'diamond' },
  { name: '法国', shortName: 'FRA', slogan: '高卢雄鸡，锋线出击', primaryColor: '#2457a6', secondaryColor: '#ffffff', accentColor: '#d9272e', stars: '★★', pattern: 'stripe' },
  { name: '英格兰', shortName: 'ENG', slogan: '三狮军团，热血主场', primaryColor: '#ffffff', secondaryColor: '#c8102e', accentColor: '#203a70', stars: '★', pattern: 'cross' },
  { name: '葡萄牙', shortName: 'POR', slogan: '红绿战袍，巨星同款', primaryColor: '#d4202f', secondaryColor: '#006b3f', accentColor: '#ffd34d', stars: '★', pattern: 'half' },
  { name: '德国', shortName: 'GER', slogan: '黑白经典，冠军底色', primaryColor: '#222222', secondaryColor: '#ffffff', accentColor: '#dd0000', stars: '★★★★', pattern: 'classic' }
]

const fallbackGoodsMap = {
  '阿根廷': [
    { name: '阿根廷主场球衣', tag: '冠军蓝白', price: '￥199', desc: '10号可定制' },
    { name: '阿根廷助威围巾', tag: '看球必备', price: '￥59', desc: '蓝白针织' },
    { name: '10号球迷纪念T恤', tag: '人气爆款', price: '￥99', desc: '世界杯纪念' }
  ],
  '巴西': [
    { name: '巴西主场球衣', tag: '五星桑巴', price: '￥189', desc: '黄绿经典' },
    { name: '巴西球迷渔夫帽', tag: '亮眼黄绿', price: '￥49', desc: '看台穿搭' },
    { name: '巴西训练足球', tag: '街头球感', price: '￥129', desc: '耐磨训练' }
  ],
  '法国': [
    { name: '法国主场球衣', tag: '深蓝战袍', price: '￥199', desc: '锋线同款' },
    { name: '法国队徽胸针', tag: '精致收藏', price: '￥29', desc: '金属徽章' },
    { name: '法国助威围巾', tag: '主场氛围', price: '￥59', desc: '蓝白红' }
  ],
  '英格兰': [
    { name: '英格兰白色球衣', tag: '三狮经典', price: '￥179', desc: '简洁主场' },
    { name: '英格兰球迷帽', tag: '复古看台', price: '￥45', desc: '日常百搭' },
    { name: '英格兰助威旗', tag: '比赛日装备', price: '￥35', desc: '宿舍可挂' }
  ],
  '葡萄牙': [
    { name: '葡萄牙红绿球衣', tag: '巨星同款', price: '￥199', desc: '热血战袍' },
    { name: '葡萄牙7号T恤', tag: '球迷收藏', price: '￥109', desc: '经典号码' },
    { name: '葡萄牙围巾', tag: '热血红绿', price: '￥59', desc: '助威神器' }
  ],
  '德国': [
    { name: '德国白色球衣', tag: '经典黑白', price: '￥179', desc: '冠军底色' },
    { name: '德国队训练外套', tag: '硬朗风格', price: '￥229', desc: '秋冬可穿' },
    { name: '德国球迷徽章', tag: '纪念收藏', price: '￥25', desc: '背包点缀' }
  ]
}

Page({
  data: {
    currentTeam: '阿根廷',
    currentTeamInfo: fallbackTeams[0],
    teams: fallbackTeams,
    goodsMap: fallbackGoodsMap,
    currentGoods: fallbackGoodsMap['阿根廷'],
    dataSource: '本地兜底'
  },

  onLoad() {
    this.loadWorldCupData()
  },

  loadWorldCupData() {
    const that = this
    util.request(api.TeamWorldCup).then(function (res) {
      if (res.errno === 0 && res.data) {
        const defaultTeam = res.data.defaultTeam || '阿根廷'
        that.setData({
          teams: res.data.teams || fallbackTeams,
          goodsMap: res.data.goodsMap || fallbackGoodsMap,
          dataSource: '后端接口'
        })
        that.setTeamGoods(defaultTeam)
      }
    }).catch(function () {
      wx.hideLoading()
      that.setTeamGoods('阿根廷')
    })
  },

  chooseTeam(e) {
    const team = e.currentTarget.dataset.team
    this.setTeamGoods(team)
  },

  setTeamGoods(team) {
    const teams = this.data.teams || []
    let currentTeamInfo = teams[0]
    for (let i = 0; i < teams.length; i++) {
      if (teams[i].name === team) {
        currentTeamInfo = teams[i]
        break
      }
    }

    this.setData({
      currentTeam: team,
      currentTeamInfo: currentTeamInfo,
      currentGoods: this.data.goodsMap[team] || []
    })
  }
})
