<template>
  <el-dialog
    :title="!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="" prop="uploadId">
      <el-input v-model="dataForm.uploadId" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="partNumber">
      <el-input v-model="dataForm.partNumber" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="etag">
      <el-input v-model="dataForm.etag" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="size">
      <el-input v-model="dataForm.size" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="storageLocation">
      <el-input v-model="dataForm.storageLocation" placeholder=""></el-input>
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
          uploadId: '',
          partNumber: '',
          etag: '',
          size: '',
          storageLocation: '',
          createdAt: ''
        },
        dataRule: {
          uploadId: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          partNumber: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          etag: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          size: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          storageLocation: [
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
              url: this.$http.adornUrl(`/generator/uploadparts/info/${this.dataForm.id}`),
              method: 'get',
              params: this.$http.adornParams()
            }).then(({data}) => {
              if (data && data.code === 0) {
                this.dataForm.uploadId = data.uploadParts.uploadId
                this.dataForm.partNumber = data.uploadParts.partNumber
                this.dataForm.etag = data.uploadParts.etag
                this.dataForm.size = data.uploadParts.size
                this.dataForm.storageLocation = data.uploadParts.storageLocation
                this.dataForm.createdAt = data.uploadParts.createdAt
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
              url: this.$http.adornUrl(`/generator/uploadparts/${!this.dataForm.id ? 'save' : 'update'}`),
              method: 'post',
              data: this.$http.adornData({
                'id': this.dataForm.id || undefined,
                'uploadId': this.dataForm.uploadId,
                'partNumber': this.dataForm.partNumber,
                'etag': this.dataForm.etag,
                'size': this.dataForm.size,
                'storageLocation': this.dataForm.storageLocation,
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
