<template>
  <el-dialog
    :title="!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="" prop="name">
      <el-input v-model="dataForm.name" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="ownerId">
      <el-input v-model="dataForm.ownerId" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="policy">
      <el-input v-model="dataForm.policy" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="quota">
      <el-input v-model="dataForm.quota" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="" prop="createdAt">
      <el-input v-model="dataForm.createdAt" placeholder=""></el-input>
    </el-form-item>
    <el-form-item label="1未被删除，0被删除" prop="isDeleted">
      <el-input v-model="dataForm.isDeleted" placeholder="1未被删除，0被删除"></el-input>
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
          name: '',
          ownerId: '',
          policy: '',
          quota: '',
          createdAt: '',
          isDeleted: ''
        },
        dataRule: {
          name: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          ownerId: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          policy: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          quota: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          createdAt: [
            { required: true, message: '不能为空', trigger: 'blur' }
          ],
          isDeleted: [
            { required: true, message: '1未被删除，0被删除不能为空', trigger: 'blur' }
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
              url: this.$http.adornUrl(`/generator/buckets/info/${this.dataForm.id}`),
              method: 'get',
              params: this.$http.adornParams()
            }).then(({data}) => {
              if (data && data.code === 0) {
                this.dataForm.name = data.buckets.name
                this.dataForm.ownerId = data.buckets.ownerId
                this.dataForm.policy = data.buckets.policy
                this.dataForm.quota = data.buckets.quota
                this.dataForm.createdAt = data.buckets.createdAt
                this.dataForm.isDeleted = data.buckets.isDeleted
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
              url: this.$http.adornUrl(`/generator/buckets/${!this.dataForm.id ? 'save' : 'update'}`),
              method: 'post',
              data: this.$http.adornData({
                'id': this.dataForm.id || undefined,
                'name': this.dataForm.name,
                'ownerId': this.dataForm.ownerId,
                'policy': this.dataForm.policy,
                'quota': this.dataForm.quota,
                'createdAt': this.dataForm.createdAt,
                'isDeleted': this.dataForm.isDeleted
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
