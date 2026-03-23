<template>
  <el-dialog
    :title="!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="" prop="userId">
      <el-input v-model="dataForm.userId" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="action">
      <el-input v-model="dataForm.action" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="resource">
      <el-input v-model="dataForm.resource" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="status">
      <el-input v-model="dataForm.status" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="errorCode">
      <el-input v-model="dataForm.errorCode" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="ip">
      <el-input v-model="dataForm.ip" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="userAgent">
      <el-input v-model="dataForm.userAgent" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="requestId">
      <el-input v-model="dataForm.requestId" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="duration">
      <el-input v-model="dataForm.duration" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="createdAt">
      <el-input v-model="dataForm.createdAt" placeholder=""></el-input>
    </el-form-item>
    </el-form>
    <span slot="footer" class="dialog-footer">
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="dataFormSubmit()">确定</el-button>
    </span>
  </el-dialog>
</template>

<script>
  export default {
    data () {
      return {
        visible: false,
        dataForm: {
          id: 0,
          userId: '',
          action: '',
          resource: '',
          status: '',
          errorCode: '',
          ip: '',
          userAgent: '',
          requestId: '',
          duration: '',
          createdAt: ''
        },
        dataRule: {
          userId: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          action: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          resource: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          status: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          errorCode: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          ip: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          userAgent: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          requestId: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          duration: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          createdAt: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ]
        }
      }
    },
    methods: {
      init (id) {
        this.dataForm.id = id || 0
        this.visible = true
        this.$nextTick(() => {
          this.$refs['dataForm'].resetFields()
          if (this.dataForm.id) {
            this.$http({
              url: this.$http.adornUrl(`/generator/auditlog/info/${this.dataForm.id}`),
              method: 'get',
              params: this.$http.adornParams()
            }).then(({data}) => {
              if (data && data.code === 0) {
                this.dataForm.userId = data.auditLog.userId
                this.dataForm.action = data.auditLog.action
                this.dataForm.resource = data.auditLog.resource
                this.dataForm.status = data.auditLog.status
                this.dataForm.errorCode = data.auditLog.errorCode
                this.dataForm.ip = data.auditLog.ip
                this.dataForm.userAgent = data.auditLog.userAgent
                this.dataForm.requestId = data.auditLog.requestId
                this.dataForm.duration = data.auditLog.duration
                this.dataForm.createdAt = data.auditLog.createdAt
              }
            })
          }
        })
      },
      // 表单提交
      dataFormSubmit () {
        this.$refs['dataForm'].validate((valid) => {
          if (valid) {
            this.$http({
              url: this.$http.adornUrl(`/generator/auditlog/${!this.dataForm.id ? 'save' : 'update'}`),
              method: 'post',
              data: this.$http.adornData({
                'id': this.dataForm.id || undefined,
                'userId': this.dataForm.userId,
                'action': this.dataForm.action,
                'resource': this.dataForm.resource,
                'status': this.dataForm.status,
                'errorCode': this.dataForm.errorCode,
                'ip': this.dataForm.ip,
                'userAgent': this.dataForm.userAgent,
                'requestId': this.dataForm.requestId,
                'duration': this.dataForm.duration,
                'createdAt': this.dataForm.createdAt
              })
            }).then(({data}) => {
              if (data && data.code === 0) {
                this.$message({
                  message: '操作成功',
                  type: 'success',
                  duration: 1500,
                  onClose: () => {
                    this.visible = false
                    this.$emit('refreshDataList')
                  }
                })
              } else {
                this.$message.error(data.msg)
              }
            })
          }
        })
      }
    }
  }
</script>
