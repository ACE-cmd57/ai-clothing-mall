<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="65px"
      label-position="left">
      <el-form-item label="用户昵称" prop="nickName" label-width="90px">
        <el-input v-model="queryParams.nickName" placeholder="请输入用户昵称" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="收货人姓名" prop="receiverName" label-width="90px">
        <el-input v-model="queryParams.receiverName" placeholder="请输入收货人姓名" clearable
          @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="queryParams.phone" placeholder="请输入手机号" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="省市区" prop="region">
        <el-input v-model="queryParams.region" placeholder="请输入省市区" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <!--      <el-form-item label="地址标记" prop="addressLabel">
        <el-input
          v-model="queryParams.addressLabel"
          placeholder="请输入地址标记"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item> -->
      <!--      <el-form-item label="默认地址标记" prop="isDefault">
        <el-select v-model="queryParams.isDefault" placeholder="请选择默认地址标记" clearable>
          <el-option
            v-for="dict in dict.type.sys_yes_no"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item> -->
<!--      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
          <el-option v-for="dict in dict.type.sys_normal_disable" :key="dict.value" :label="dict.label"
            :value="dict.value" />
        </el-select>
      </el-form-item> -->
      <el-form-item style="float: right; ">
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
<!--      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd"
          v-hasPermi="['mall:address:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate"
          v-hasPermi="['mall:address:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['mall:address:remove']">删除</el-button>
      </el-col> -->
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"
          v-hasPermi="['mall:address:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="addressList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="left" />
      <el-table-column label="地址ID" align="center" prop="id" />
      <el-table-column label="用户昵称" align="center" prop="nickName" />
      <el-table-column label="收货人姓名" align="center" prop="receiverName" />
      <el-table-column label="手机号" align="center" prop="phone" />
      <el-table-column label="省市区" align="center" prop="region" width="148px" />
      <el-table-column label="详细地址" align="center" prop="detailAddress" width="200px" />
      <el-table-column label="地址标记" align="center" prop="addressLabel" />
      <el-table-column label="默认地址标记" align="center" prop="isDefault">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.mall_default_flag" :value="scope.row.isDefault" />
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.sys_normal_disable" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" />
<!--      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['mall:address:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
            v-hasPermi="['mall:address:remove']">删除</el-button>
        </template>
      </el-table-column> -->
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <!-- 添加或修改用户收货地址（省市区合并）对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px" label-position="left">
        <el-form-item label="用户名称" prop="nickName">
          <el-input v-model="form.nickName" placeholder="请输入用户名称" />
        </el-form-item>
        <el-form-item label="收货人姓名" prop="receiverName" >
          <el-input v-model="form.receiverName" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="省市区" prop="region">
          <el-input v-model="form.region" placeholder="请输入省市区，格式如：浙江省杭州市西湖区" />
        </el-form-item>
        <el-form-item label="详细地址" prop="detailAddress">
          <el-input v-model="form.detailAddress" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="地址标记" prop="addressLabel">
          <el-input v-model="form.addressLabel" placeholder="请输入地址标记" />
        </el-form-item>
        <el-form-item label="默认地址标记">
          <el-radio-group v-model="form.isDefault">
            <el-radio v-for="dict in dict.type.mall_default_flag" :key="dict.value"
              :label="parseInt(dict.value)">{{dict.label}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio v-for="dict in dict.type.sys_normal_disable" :key="dict.value"
              :label="parseInt(dict.value)">{{dict.label}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
        </el-form-item>
      </el-form>
 <!--     <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div> -->
    </el-dialog>
  </div>
</template>

<script>
  import {
    listAddress,
    getAddress,
    delAddress,
    addAddress,
    updateAddress
  } from "@/api/mall/address";

  export default {
    name: "Address",
    dicts: ['sys_yes_no', 'sys_normal_disable', 'mall_default_flag'],
    data() {
      return {
        // 遮罩层
        loading: true,
        // 选中数组
        ids: [],
        // 非单个禁用
        single: true,
        // 非多个禁用
        multiple: true,
        // 显示搜索条件
        showSearch: true,
        // 总条数
        total: 0,
        // 用户收货地址（省市区合并）表格数据
        addressList: [],
        // 弹出层标题
        title: "",
        // 是否显示弹出层
        open: false,
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          userId: null,
          nickName:null,
          receiverName: null,
          phone: null,
          region: null,
          detailAddress: null,
          addressLabel: null,
          isDefault: null,
          status: null,
        },
        // 表单参数
        form: {},
        // 表单校验
        rules: {
          userId: [{
            required: true,
            message: "用户ID不能为空",
            trigger: "blur"
          }],
          receiverName: [{
            required: true,
            message: "收货人姓名不能为空",
            trigger: "blur"
          }],
          phone: [
            {required: true,message: "手机号不能为空",trigger: "blur"},
            {pattern: /^1[3-9]\d{9}$/, message: "请输入有效的手机号", trigger: "blur"}
            ],
          region: [{
            required: true,
            message: "省市区不能为空",
            trigger: "blur"
          }],
          detailAddress: [{
            required: true,
            message: "详细地址不能为空",
            trigger: "blur"
          }],
          isDefault: [{
            required: true,
            message: "默认地址标记不能为空",
            trigger: "blur"
          }],
          status: [{
            required: true,
            message: "状态不能为空",
            trigger: "blur"
          }],
        }
      };
    },
    created() {
      this.getList();
    },
    methods: {
      /** 查询用户收货地址（省市区合并）列表 */
      getList() {
        this.loading = true;
        listAddress(this.queryParams).then(response => {
          this.addressList = response.rows;
          this.total = response.total;
          this.loading = false;
        });
      },
      // 取消按钮
      cancel() {
        this.open = false;
        this.reset();
      },
      // 表单重置
      reset() {
        this.form = {
          id: null,
          userId: null,
          receiverName: null,
          phone: null,
          region: null,
          detailAddress: null,
          addressLabel: null,
          isDefault: 0,
          createTime: null,
          updateTime: null,
          status: 0,
          remark: null
        };
        this.resetForm("form");
      },
      /** 搜索按钮操作 */
      handleQuery() {
        this.queryParams.pageNum = 1;
        this.getList();
      },
      /** 重置按钮操作 */
      resetQuery() {
        this.resetForm("queryForm");
        this.handleQuery();
      },
      // 多选框选中数据
      handleSelectionChange(selection) {
        this.ids = selection.map(item => item.id)
        this.single = selection.length !== 1
        this.multiple = !selection.length
      },
      // /** 新增按钮操作 */
      // handleAdd() {
      //   this.reset();
      //   this.open = true;
      //   this.title = "添加用户收货地址（省市区合并）";
      // },
      // /** 修改按钮操作 */
      // handleUpdate(row) {
      //   this.reset();
      //   const id = row.id || this.ids
      //   getAddress(id).then(response => {
      //     this.form = response.data;
      //     this.open = true;
      //     this.title = "修改用户收货地址（省市区合并）";
      //   });
      // },
      /** 提交按钮 */
      // submitForm() {
      //   this.$refs["form"].validate(valid => {
      //     if (valid) {
      //       if (this.form.id != null) {
      //         updateAddress(this.form).then(response => {
      //           this.$modal.msgSuccess("修改成功");
      //           this.open = false;
      //           this.getList();
      //         });
      //       } else {
      //         addAddress(this.form).then(response => {
      //           this.$modal.msgSuccess("新增成功");
      //           this.open = false;
      //           this.getList();
      //         });
      //       }
      //     }
      //   });
      // },
      /** 删除按钮操作 */
      // handleDelete(row) {
      //   const ids = row.id || this.ids;
      //   this.$modal.confirm('是否确认删除用户收货地址（省市区合并）编号为"' + ids + '"的数据项？').then(function() {
      //     return delAddress(ids);
      //   }).then(() => {
      //     this.getList();
      //     this.$modal.msgSuccess("删除成功");
      //   }).catch(() => {});
      // },
      /** 导出按钮操作 */
      handleExport() {
        this.download('mall/address/export', {
          ...this.queryParams
        }, `address_${new Date().getTime()}.xlsx`)
      }
    }
  };
</script>
