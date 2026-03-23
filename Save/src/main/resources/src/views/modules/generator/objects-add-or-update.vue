<template>
  <el-dialog
    :title="!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="" prop="bucketId">
      <el-input v-model="dataForm.bucketId" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="key">
      <el-input v-model="dataForm.key" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="size">
      <el-input v-model="dataForm.size" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="contentType">
      <el-input v-model="dataForm.contentType" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="etag">
      <el-input v-model="dataForm.etag" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="storageLocation">
      <el-input v-model="dataForm.storageLocation" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="storageType">
      <el-input v-model="dataForm.storageType" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="version">
      <el-input v-model="dataForm.version" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="metadata">
      <el-input v-model="dataForm.metadata" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="createdAt">
      <el-input v-model="dataForm.createdAt" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="updatedAt">
      <el-input v-model="dataForm.updatedAt" placeholder=""></el-input>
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
          bucketId: '',
          key: '',
          size: '',
          contentType: '',
          etag: '',
          storageLocation: '',
          storageType: '',
          version: '',
          metadata: '',
          createdAt: '',
          updatedAt: ''
        },
        dataRule: {
          bucketId: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          key: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          size: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          contentType: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          etag: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          storageLocation: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          storageType: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          version: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          metadata: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          createdAt: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          updatedAt: [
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
              url: this.$http.adornUrl(`/generator/objects/info/${this.dataForm.id}`),
              method: 'get',
              params: this.$http.adornParams()
            }).then(({data}) => {
              if (data && data.code === 0) {
                this.dataForm.bucketId = data.objects.bucketId
                this.dataForm.key = data.objects.key
                this.dataForm.size = data.objects.size
                this.dataForm.contentType = data.objects.contentType
                this.dataForm.etag = data.objects.etag
                this.dataForm.storageLocation = data.objects.storageLocation
                this.dataForm.storageType = data.objects.storageType
                this.dataForm.version = data.objects.version
                this.dataForm.metadata = data.objects.metadata
                this.dataForm.createdAt = data.objects.createdAt
                this.dataForm.updatedAt = data.objects.updatedAt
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
              url: this.$http.adornUrl(`/generator/objects/${!this.dataForm.id ? 'save' : 'update'}`),
              method: 'post',
              data: this.$http.adornData({
                'id': this.dataForm.id || undefined,
                'bucketId': this.dataForm.bucketId,
                'key': this.dataForm.key,
                'size': this.dataForm.size,
                'contentType': this.dataForm.contentType,
                'etag': this.dataForm.etag,
                'storageLocation': this.dataForm.storageLocation,
                'storageType': this.dataForm.storageType,
                'version': this.dataForm.version,
                'metadata': this.dataForm.metadata,
                'createdAt': this.dataForm.createdAt,
                'updatedAt': this.dataForm.updatedAt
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
