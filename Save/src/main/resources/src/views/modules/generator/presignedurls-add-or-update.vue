<template>
  <el-dialog
    :title="!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="" prop="bucketName">
      <el-input v-model="dataForm.bucketName" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="objectKey">
      <el-input v-model="dataForm.objectKey" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="token">
      <el-input v-model="dataForm.token" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="method">
      <el-input v-model="dataForm.method" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="expiresAt">
      <el-input v-model="dataForm.expiresAt" placeholder=""></el-input>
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
          bucketName: '',
          objectKey: '',
          token: '',
          method: '',
          expiresAt: '',
          createdAt: ''
        },
        dataRule: {
          bucketName: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          objectKey: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          token: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          method: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          expiresAt: [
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
              url: this.$http.adornUrl(`/generator/presignedurls/info/${this.dataForm.id}`),
              method: 'get',
              params: this.$http.adornParams()
            }).then(({data}) => {
              if (data && data.code === 0) {
                this.dataForm.bucketName = data.presignedUrls.bucketName
                this.dataForm.objectKey = data.presignedUrls.objectKey
                this.dataForm.token = data.presignedUrls.token
                this.dataForm.method = data.presignedUrls.method
                this.dataForm.expiresAt = data.presignedUrls.expiresAt
                this.dataForm.createdAt = data.presignedUrls.createdAt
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
              url: this.$http.adornUrl(`/generator/presignedurls/${!this.dataForm.id ? 'save' : 'update'}`),
              method: 'post',
              data: this.$http.adornData({
                'id': this.dataForm.id || undefined,
                'bucketName': this.dataForm.bucketName,
                'objectKey': this.dataForm.objectKey,
                'token': this.dataForm.token,
                'method': this.dataForm.method,
                'expiresAt': this.dataForm.expiresAt,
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
