<template>
  <el-dialog
    :title="!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="" prop="uploadId">
      <el-input v-model="dataForm.uploadId" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="bucketId">
      <el-input v-model="dataForm.bucketId" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="objectKey">
      <el-input v-model="dataForm.objectKey" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="contentType">
      <el-input v-model="dataForm.contentType" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="metadata">
      <el-input v-model="dataForm.metadata" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="initiated">
      <el-input v-model="dataForm.initiated" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="status">
      <el-input v-model="dataForm.status" placeholder=""></el-input>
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
          uploadId: '',
          bucketId: '',
          objectKey: '',
          contentType: '',
          metadata: '',
          initiated: '',
          status: ''
        },
        dataRule: {
          uploadId: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          bucketId: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          objectKey: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          contentType: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          metadata: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          initiated: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          status: [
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
              url: this.$http.adornUrl(`/generator/multipartuploads/info/${this.dataForm.id}`),
              method: 'get',
              params: this.$http.adornParams()
            }).then(({data}) => {
              if (data && data.code === 0) {
                this.dataForm.uploadId = data.multipartUploads.uploadId
                this.dataForm.bucketId = data.multipartUploads.bucketId
                this.dataForm.objectKey = data.multipartUploads.objectKey
                this.dataForm.contentType = data.multipartUploads.contentType
                this.dataForm.metadata = data.multipartUploads.metadata
                this.dataForm.initiated = data.multipartUploads.initiated
                this.dataForm.status = data.multipartUploads.status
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
              url: this.$http.adornUrl(`/generator/multipartuploads/${!this.dataForm.id ? 'save' : 'update'}`),
              method: 'post',
              data: this.$http.adornData({
                'id': this.dataForm.id || undefined,
                'uploadId': this.dataForm.uploadId,
                'bucketId': this.dataForm.bucketId,
                'objectKey': this.dataForm.objectKey,
                'contentType': this.dataForm.contentType,
                'metadata': this.dataForm.metadata,
                'initiated': this.dataForm.initiated,
                'status': this.dataForm.status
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
