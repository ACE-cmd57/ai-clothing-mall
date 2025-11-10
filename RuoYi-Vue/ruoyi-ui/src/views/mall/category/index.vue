<template>
  <div class="app-container">
    <!-- 搜索区域 -->
    <!-- <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="分类名称" prop="categoryName">
        <el-input
          v-model="queryParams.categoryName"
          placeholder="请输入分类名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="父分类ID" prop="parentId">
        <el-input
          v-model="queryParams.parentId"
          placeholder="请输入父分类ID"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="排序号" prop="sortOrder">
        <el-input
          v-model="queryParams.sortOrder"
          placeholder="请输入排序号"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form> -->

    <!-- 工具栏 -->
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAddRoot"
          v-hasPermi="['mall:category:add']"
        >新增根分类</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>
    <!-- <tree-select ref="tree" v-model="categoryList" :options="categoryList" :default-expand-all="true" :load="load" :expand-on-click-node="false"></tree-select> -->
    <!-- 树形表格 -->
    <el-table
      v-if="refreshTable"
      v-loading="loading"
      :data="categoryList"
      row-key="categoryId"
      :default-expand-all="isExpandAll"
      :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
      style="width: 100%"
      border
    >
      <el-table-column label="分类名称" prop="categoryName" min-width="200" />
      <el-table-column label="图标" align="center" prop="thumb" width="100">
        <template slot-scope="scope">
          <ImagePreview v-if="scope.row.thumb" :src="scope.row.thumb" width="50" height="50" />
       </template>
      </el-table-column>
      <el-table-column label="排序号" align="center" prop="sortOrder" width="100" />
      <el-table-column label="状态" align="center" width="100">
        <template slot-scope="scope">
          <el-tag size="small" :type="scope.row.status === 1 ? 'success' : 'danger'">
            {{ scope.row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>

      <!-- 操作列 -->
      <el-table-column label="操作" align="center" width="200" fixed="right">
        <template slot-scope="scope">
          <el-button
            v-if="scope.row.status === 1"
            size="mini"
            type="text"
            icon="el-icon-plus"
            @click="handleAddChild(scope.row)"
            v-hasPermi="['mall:category:add']"
          >新增子类</el-button>

          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['mall:category:edit']"
          >修改</el-button>

          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['mall:category:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 表单弹窗（新增/编辑） -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <!-- 父分类字段：根据操作类型动态切换 -->
        <el-form-item label="父分类" prop="parentId">
          <!-- 新增根分类：只读显示 -->
          <template v-if="title === '新增根分类'">
            <el-input v-model="form.parentNameDisplay" disabled placeholder="根分类" />
          </template>
          <!-- 新增子分类：只读显示当前父类路径 -->
          <template v-else-if="title.startsWith('新增子分类')">
            <el-input v-model="form.parentNameDisplay" disabled placeholder="父分类" />
          </template>
          <!-- 编辑：可选择 -->
          <template v-else>
            <el-cascader
              v-model="form.parentId"
              :options="cascaderOptions"
              :props="{ checkStrictly: true, value: 'categoryId', label: 'categoryName', children: 'children' }"
              placeholder="请选择父分类"
              clearable
              filterable
              @change="onCascaderChange"
            >
              <template #default="{ data }">
                {{ data.categoryName }}
              </template>
            </el-cascader>
          </template>
        </el-form-item>

        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" placeholder="请输入分类名称" />
        </el-form-item>

        <el-form-item label="图标" prop="thumb"> 
           <ImageUpload v-model="form.thumb" :limit="1" />
        </el-form-item>

        <el-form-item label="排序号" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" controls-position="right" />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listCategory, getCategory, delCategory, addCategory, updateCategory } from "@/api/mall/category";

export default {
  name: "Category",
  data() {
    return {
      refreshTable: true,
      loading: true,
      showSearch: true,
      total: 0,
      categoryList: [],
      categoryOptions: [],
      cascaderOptions: [],
      // 是否展开，默认全部展开
      isExpandAll: true,
      open: false,
      title: "",
      queryParams: {
        pageNum: 1,
        pageSize: 1000,
        categoryName: null,
        parentId: null,
        sortOrder: null,
      },
      form: {
        categoryId: null,
        categoryName: null,
        parentId: '0',
        parentNameDisplay: '根分类',
        sortOrder: 0,
        status: 1,
        remark: null
      },
      rules: {
        categoryName: [
          { required: true, message: "分类名称不能为空", trigger: "blur" }
        ],
        parentId: [
          { required: true, message: "父分类不能为空", trigger: "change" }
        ],
        sortOrder: [
          { required: true, message: "排序号不能为空", trigger: "blur" }
        ]
      }
    };
  },
  created() {
    this.getList();
    this.loadCategoryOptions();
  },
  methods: {
    getList() {
      this.loading = true;
      listCategory({ ...this.queryParams, pageNum: 1, pageSize: 1000 }).then(response => {
        this.categoryList = this.buildTree(response.rows);
        this.loading = false;
      });
    },
/** 展开/折叠操作 */
    toggleExpandAll() {
      this.refreshTable = false;
      this.isExpandAll = !this.isExpandAll;
      this.$nextTick(() => {
        this.refreshTable = true;
      });
    },
    buildTree(list) {
      const map = {};
      const roots = [];

      list.forEach(item => {
        item.categoryId = String(item.categoryId);
        item.parentId = String(item.parentId || '0');
        map[item.categoryId] = { ...item, children: [] };
      });

      list.forEach(item => {
        const id = String(item.categoryId);
        const pid = String(item.parentId || '0');
        if (pid === '0') {
          roots.push(map[id]);
        } else if (map[pid]) {
          map[pid].children.push(map[id]);
        }
      });

      return roots;
    },

    loadCategoryOptions() {
      listCategory({ pageNum: 1, pageSize: 1000 }).then(response => {
        const list = response.rows.map(item => ({
          ...item,
          categoryId: String(item.categoryId),
          parentId: String(item.parentId || '0')
        }));

        const map = { '0': { categoryId: '0', categoryName: '根分类', children: [] } };
        list.forEach(item => {
          map[item.categoryId] = { ...item, children: [] };
        });

        list.forEach(item => {
          const pid = item.parentId || '0';
          if (map[pid]) {
            map[pid].children.push(map[item.categoryId]);
          }
        });

        this.categoryOptions = [map['0']];
      });
    },

    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },

    resetQuery() {
      this.$refs["queryForm"].resetFields();
      this.handleQuery();
    },

    handleAddRoot() {
      this.reset();
      this.form.parentId = '0';
      this.form.parentNameDisplay = '根分类';
      this.open = true;
      this.title = "新增根分类";
    },

    handleAddChild(row) {
      this.reset();
      this.form.parentId = String(row.categoryId);
      // 构建路径：根分类 / 当前父类名
      this.form.parentNameDisplay = `根分类 / ${row.categoryName}`;
      this.open = true;
      this.title = `新增子分类（父级：${row.categoryName}）`;
    },

    handleUpdate(row) {
      this.reset();
      getCategory(row.categoryId).then(response => {
        this.form = { 
          ...response.data, 
          parentId: String(response.data.parentId || '0'),
          parentNameDisplay: '根分类'
        };
        this.open = true;
        this.title = "修改商品分类";
        this.cascaderOptions = this.categoryOptions;
      });
    },

    onCascaderChange(value) {
      // 防止误改
      if (this.title === '新增根分类') {
        this.$message.warning('新增根分类时不能更改父级！');
        this.form.parentId = '0';
      }
    },

    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          const data = { ...this.form };
          // 提交时：如果 parentId 是 '0'，传 null；否则转为数字
          data.parentId = data.parentId === '0' ? null : Number(data.parentId);
          data.sortOrder = Number(data.sortOrder);
          data.status = Number(data.status);
          delete data.parentNameDisplay;

          if (data.categoryId) {
            updateCategory(data).then(() => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
              this.loadCategoryOptions();
            });
          } else {
            addCategory(data).then(() => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
              this.loadCategoryOptions();
            });
          }
        }
      });
    },

    handleDelete(row) {
      this.$modal.confirm(`是否确认删除分类 "${row.categoryName}"？`).then(() => {
        return delCategory(row.categoryId);
      }).then(() => {
        this.$modal.msgSuccess("删除成功");
        this.getList();
        this.loadCategoryOptions();
      }).catch(() => {});
    },

    cancel() {
      this.open = false;
      this.reset();
    },

    reset() {
      this.form = {
        categoryId: null,
        categoryName: null,
        parentId: '0',
        parentNameDisplay: '根分类',
        sortOrder: 0,
        status: 1,
        remark: null
      };
    }
  }
};
</script>

<style scoped>
.el-table .cell {
  white-space: nowrap;
}
</style>