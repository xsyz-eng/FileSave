<template>
  <el-dialog
    :title="!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="" prop="resourceType">
      <el-input v-model="dataForm.resourceType" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="resourceId">
      <el-input v-model="dataForm.resourceId" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="granteeType">
      <el-input v-model="dataForm.granteeType" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="granteeId">
      <el-input v-model="dataForm.granteeId" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="permission">
      <el-input v-model="dataForm.permission" placeholder=""></el-input>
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
          resourceType: '',
          resourceId: '',
          granteeType: '',
          granteeId: '',
          permission: '',
          createdAt: ''
        },
        dataRule: {
          resourceType: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          resourceId: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          granteeType: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          granteeId: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          permission: [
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
              url: this.$http.adornUrl(`/generator/aclrules/info/${this.dataForm.id}`),
              method: 'get',
              params: this.$http.adornParams()
            }).then(({data}) => {
              if (data && data.code === 0) {
                this.dataForm.resourceType = data.aclRules.resourceType
                this.dataForm.resourceId = data.aclRules.resourceId
                this.dataForm.granteeType = data.aclRules.granteeType
                this.dataForm.granteeId = data.aclRules.granteeId
                this.dataForm.permission = data.aclRules.permission
                this.dataForm.createdAt = data.aclRules.createdAt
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
              url: this.$http.adornUrl(`/generator/aclrules/${!this.dataForm.id ? 'save' : 'update'}`),
              method: 'post',
              data: this.$http.adornData({
                'id': this.dataForm.id || undefined,
                'resourceType': this.dataForm.resourceType,
                'resourceId': this.dataForm.resourceId,
                'granteeType': this.dataForm.granteeType,
                'granteeId': this.dataForm.granteeId,
                'permission': this.dataForm.permission,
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
