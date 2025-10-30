export interface UserInfo {
  userId: number
  userName: string
  nickName: string
  email: string
  phonenumber: string
  sex: string
  avatar: string
  status: string
  delFlag: string
  loginIp: string
  loginDate: string
  createTime: string
  updateTime: string
  roles: Role[]
}

export interface Role {
  roleId: number
  roleName: string
  roleKey: string
  roleSort: number
  dataScope: string
  menuCheckStrictly: boolean
  deptCheckStrictly: boolean
  status: string
  delFlag: string
  createTime: string
  updateTime: string
  remark: string
}

export interface LoginForm {
  username: string
  password: string
  code: string
  uuid: string
}

export interface Device {
  id: number
  deviceCode: string
  deviceName: string
  deviceType: number
  protocolType: number
  ipAddress: string
  port: number
  rtspUrl: string
  rtmpUrl: string
  gb28181Code: string
  username: string
  password: string
  status: number
  streamType: number
  location: string
  description: string
  createTime: string
  updateTime: string
}

export interface AiTask {
  id: number
  taskCode: string
  taskName: string
  taskType: number
  status: number
  progress: number
  priority: number
  deviceIds: string
  algorithmParams: string
  startTime: string
  endTime: string
  createTime: string
  updateTime: string
  description: string
}