<template>
  <div class="app-container">
    <!-- 查询表单 -->
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <!-- 商品名称 - 下拉选择 -->
      <el-form-item label="商品名称" prop="productName">
        <el-select
          v-model="queryParams.productName"
          placeholder="请选择商品名称"
          clearable
          filterable
          style="width: 180px"
          @change="handleQuery"
        >
          <el-option
            v-for="item in productOptions"
            :key="item.productId"
            :label="item.productName"
            :value="item.productName"
          />
        </el-select>
      </el-form-item>

      <!-- 所属分类 - 下拉选择 -->
       <el-form-item label="所属分类" prop="categoryId">
        <treeselect
          v-model="queryParams.categoryId"
          :options="categoryOptions"
          :show-count="true"
          placeholder="请选择所属分类"
          :default-expand-all="false"
          :expand-on-click="true"
          :searchable="true"
          :multiple="false"
          style="width: 180px"
          @change="handleQuery" 
        >
      </treeselect>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 操作按钮 -->
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['mall:product:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['mall:product:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['mall:product:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['mall:product:export']"
        >导出</el-button>
      </el-col>
      <!-- 批量上架 -->
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-top"
          size="mini"
          :disabled="ids.length === 0"
          @click="handleBatchStatus(0)"
          v-hasPermi="['mall:product:edit']"
        >上架</el-button>
      </el-col>

      <!-- 批量下架 -->
      <el-col :span="1.5">
        <el-button
          type="info"
          plain
          icon="el-icon-bottom"
          size="mini"
          :disabled="ids.length === 0"
          @click="handleBatchStatus(1)"
          v-hasPermi="['mall:product:edit']"
        >下架</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <!-- 数据表格 -->
    <el-table v-loading="loading" :data="productList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="商品名称" align="center" prop="productName" />
      <el-table-column label="分类" prop="categoryName" />
      <el-table-column label="网络图片路径" align="center" width="150">
        <template slot-scope="scope">
          <img
            :src="scope.row.neturl"
            alt="网络图片"
            style="width: 80px; height: 60px; object-fit: cover; border: 1px solid #ddd; border-radius: 4px;"
            @error="handleImageError"
          />
        </template>
      </el-table-column>
      <el-table-column label="图片路径" align="center" prop="thumb" width="100">
        <template slot-scope="scope">
          <ImagePreview v-if="scope.row.thumb" :src="scope.row.thumb" width="50" height="50" />
       </template>
      </el-table-column>
      <!-- <el-table-column label="图片路径" align="center" width="150">
        <template slot-scope="scope">
          <img
            :src="scope.row.thumb"
            alt="本地图片"
            style="width: 80px; height: 60px; object-fit: cover; border: 1px solid #ddd; border-radius: 4px;"
            @error="handleImageError"
          />
        </template>
      </el-table-column> -->
      <el-table-column label="商品详情" align="center" prop="description" />
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.mall_product_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['mall:product:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['mall:product:remove']"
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

    <!-- 添加或修改商品信息对话框 -->
<el-dialog :title="title" :visible.sync="open" width="1200px" append-to-body @close="cancel">
  <el-tabs v-model="activeTab" type="card">
    <!-- Tab 1: 基本信息 -->
    <el-tab-pane label="基本信息" name="basic">
      <el-form ref="form" :model="form" :rules="rules" label-width="80px" style="padding: 20px;">
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入商品名称" 
                    :disabled="form.productId !== null" />
        </el-form-item>
            <el-form-item label="所属分类" prop="categoryId">
              <treeselect
                v-model="form.categoryId"
                :options="categoryOptions"
                :show-count="true"
                placeholder="请选择所属分类"
                :default-expand-all="false" 
                :expand-on-click="true"      
                :searchable="true"
                :multiple="false"
              />
            </el-form-item>

        <!-- <el-form-item label="所属分类" prop="categoryId">
           
          <el-select v-model="form.categoryId" placeholder="请选择所属分类" clearable style="width: 100%">
            <el-option
              v-for="item in categoryOptions"
              :key="item.categoryId"
              :label="item.categoryName"
              :value="item.categoryId"
            />
          </el-select>
        </el-form-item> -->

        <el-form-item label="网络图片" prop="neturl">
          <el-input v-model="form.neturl" placeholder="请输入网络图片路径" />
        </el-form-item>
        <el-form-item label="缩略图" prop="thumb">
         <ImageUpload v-model="form.thumb" :limit="1" />
        </el-form-item>

        <el-form-item label="商品详情" prop="description">
          <el-input v-model="form.description" type="textarea" placeholder="请输入商品详情" />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择商品状态" clearable style="width: 100%">
            <el-option
              v-for="dict in dict.type.mall_product_status"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注信息" />
        </el-form-item>
      </el-form>
    </el-tab-pane>

    <!-- Tab 2: SKU 管理 -->
  <!-- 去掉固定 padding，用 el-card 或外层容器控制间距 -->
<el-tab-pane label="SKU管理" name="sku">
  <!-- 使用 margin/padding 控制内边距 -->
  <div style="padding: 15px;">
    <!-- 操作按钮 -->
    <el-button size="small" type="primary" icon="el-icon-plus" @click="addSkuRow">新增SKU</el-button>
    <el-button size="small" type="danger" icon="el-icon-delete" @click="deleteSelectedSkus" :disabled="selectedSkus.length === 0" style="margin-left: 10px;">
      删除选中
    </el-button>

    <!-- 表格：设置 width="100%" 自动撑满 -->
    <el-table 
      :data="form.skus" 
      border 
      style="width: 100%; margin-top: 15px;" 
      @selection-change="handleSkuSelectionChange"
    >
      <el-table-column type="selection" width="50" align="center" />
      
      <el-table-column label="颜色" prop="color" min-width="150">
        <template slot-scope="scope">
          <el-select v-model="scope.row.color" placeholder="选择颜色" style="width: 100%">
            <el-option
              v-for="dict in dict.type.mall_sku_color"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </template>
      </el-table-column>

      <el-table-column label="尺码" prop="size" min-width="150">
        <template slot-scope="scope">
          <el-select v-model="scope.row.size" placeholder="选择尺码" style="width: 100%">
            <el-option
              v-for="dict in dict.type.mall_sku_size"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </template>
      </el-table-column>

      <el-table-column label="原价" prop="oldPrice" min-width="150">
        <template slot-scope="scope">
          <el-input-number v-model="scope.row.oldPrice" :precision="2" :min="0" style="width: 100%" controls-position="right" />
        </template>
      </el-table-column>

      <el-table-column label="售价" prop="salePrice" min-width="150">
        <template slot-scope="scope">
          <el-input-number v-model="scope.row.salePrice" :precision="2" :min="0" style="width: 100%" controls-position="right" />
        </template>
      </el-table-column>

      <el-table-column label="成本价" prop="costPrice" min-width="150">
        <template slot-scope="scope">
          <el-input-number v-model="scope.row.costPrice" :precision="2" :min="0" style="width: 100%" controls-position="right" />
        </template>
      </el-table-column>

      <el-table-column label="库存" prop="stock" min-width="100">
        <template slot-scope="scope">
          <el-input-number v-model="scope.row.stock" :min="0" style="width: 100%" controls-position="right" />
        </template>
      </el-table-column>

      <el-table-column label="启用" prop="status" width="80" align="center">
        <template slot-scope="scope">
          <el-switch v-model="scope.row.status" :active-value="1" :inactive-value="0" />
        </template>
      </el-table-column>
    </el-table>
  </div>
</el-tab-pane>

<!-- 图片管理 - 上传组件 -->
<el-tab-pane label="图片管理" name="images">
  <div style="padding: 10px;">
   <el-upload
  action="http://localhost:8080/common/upload"
  :headers="uploadHeaders"  
  :on-success="handleImageUploadSuccess"
  :on-remove="handleImageRemove"
  :on-preview="handlePictureCardPreview"
  :file-list="uploadFileList"
  list-type="picture-card"
  multiple
>
  <i class="el-icon-plus"></i>
</el-upload>

    <el-dialog :visible.sync="imagePreviewVisible">
      <img width="100%" :src="imagePreviewUrl" alt="预览" />
    </el-dialog>

    <!-- 图片备注输入 -->
    <div v-if="form.images.length > 0" style="margin-top: 15px;">
      <h4>图片备注</h4>
      <el-row :gutter="10">
        <el-col v-for="(img, index) in form.images" :key="index" :span="12" style="margin-bottom: 10px;">
          <el-input
            v-model="img.remark"
            placeholder="请输入该图片备注"
            size="small"
          >
            <template slot="prepend">
              <img :src="img.imageUrl" style="width: 40px; height: 30px; object-fit: cover;" />
            </template>
          </el-input>
        </el-col>
      </el-row>
    </div>
  </div>
</el-tab-pane>
  </el-tabs>

  <!-- 对话框底部按钮 -->
  <div slot="footer" class="dialog-footer">
    <el-button type="primary" @click="submitForm">确 定</el-button>
    <el-button @click="cancel">取 消</el-button>
  </div>
</el-dialog>
  </div>
</template>

<script>
import { listProduct, getProduct, delProduct, addProduct, updateProduct,categoryTreeSelect , updateProductStatus} from "@/api/mall/product";
import { listCategory } from "@/api/mall/category";
import { listSku } from "@/api/mall/sku";      // 新增
import { listImage } from "@/api/mall/image";  // 新增
import { getToken } from '@/utils/auth';
import Treeselect from "@riophae/vue-treeselect";
import "@riophae/vue-treeselect/dist/vue-treeselect.css";
export default {
  name: "Product",
  dicts: ['mall_product_status', 'mall_sku_color', 'mall_sku_size'],
  components: { Treeselect },
  data() {
  return {
     token: '', // 用于上传组件
    uploadHeaders: {}, // ✅ 新增：上传请求头
    defaultImg: require('@/assets/images/default-image.png'),
    productOptions: [],
    categoryOptions: [],
    loading: true,
    ids: [],
    single: true,
    multiple: true,
    showSearch: true,
    total: 0,
    productList: [],
    title: "",
    open: false,
    activeTab: 'basic', // 当前激活的 tab
    selectedSkus: [],   // 选中的 SKU 行
    selectedImages: [], // 选中的图片行
    uploadFileList: [], // 用于 el-upload 的文件列表
    imagePreviewUrl: '',
    imagePreviewVisible: false, 
    queryParams: {
      pageNum: 1,
      pageSize: 10,
      productName: null,
      categoryId: null
    },

    form: {
      productId: null,
      productName: null,
      categoryId: null,
      neturl: null,
      thumb: null,
      description: null,
      status: null,
      remark: null,
      // 新增字段：嵌套的 SKU 和 图片列表
      skus: [],     // SKU 列表
      images: []    // 图片列表
    },

    rules: {
      productName: [{ required: true, message: "商品名称不能为空", trigger: "blur" }],
      categoryId: [{ required: true, message: "所属分类不能为空", trigger: "change" }],
      status: [{ required: true, message: "状态不能为空", trigger: "change" }]
    }
  };
},
  created() {
      this.token = getToken();
      this.uploadHeaders = {
        Authorization: 'Bearer ' + this.token
      };
      this.getProductOptions();
      this.getCategoryTree();
      this.getList();
},
  methods: {
    // 图片加载失败时显示默认图
    handleImageError(event) {
      event.target.src = this.defaultImg;
    },

    // 获取商品名称下拉数据
    getProductOptions() {
      listProduct({ pageNum: 1, pageSize: 999 }).then(response => {
        this.productOptions = response.rows || [];
      }).catch(err => {
        console.error('获取商品列表失败:', err);
      });
    },

    // 获取分类下拉数据
    getCategoryOptions() {
      listCategory({ pageNum: 1, pageSize: 999 }).then(response => {
        this.categoryOptions = response.rows || [];
      }).catch(err => {
        console.error('获取分类列表失败:', err);
      });
    },
    /** 查询部门下拉树结构 */
    getCategoryTree() {
      categoryTreeSelect().then(response => {
        this.categoryOptions = response.data;
      });
    },
       // 筛选节点
    filterNode(value, data) {
      if (!value) return true;
      return data.label.indexOf(value) !== -1;
    },
    // 节点单击事件
    handleNodeClick(data) {
      this.queryParams.categoryId = data.id;
      this.handleQuery();
    },
    // 获取商品列表
    getList() {
      this.loading = true;
      listProduct(this.queryParams).then(response => {
        this.productList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },

    // 取消操作
    cancel() {
      this.open = false;
      this.reset();
    },
// 批量修改商品状态（上架/下架）
handleBatchStatus(status) {
  const statusText = status === 0 ? '上架' : '下架';
  this.$confirm(`确定要${statusText}选中的 ${this.ids.length} 个商品吗？`, '提示', {
    type: 'warning'
  }).then(() => {
    // 调用批量更新状态的 API
    updateProductStatus({ ids: this.ids, status }).then(() => {
      this.$modal.msgSuccess(`${statusText}成功`);
      this.getList(); // 刷新列表
    }).catch(err => {
      this.$modal.msgError(`${statusText}失败：${err.message || ''}`);
    });
  }).catch(() => {});
},

    reset() {
  this.form = {
    productId: null,
    productName: null,
    categoryId: null,
    neturl: null,
    thumb: null,
    description: null,
    status: null,
    remark: null,
    skus: [],   // 清空 SKU
    images: []  // 清空图片
  };
  this.selectedSkus = [];
  this.selectedImages = [];
  this.activeTab = 'basic';
  this.resetForm("form");
},

    // 搜索
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },

    // 重置查询
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },

    // 多选变化
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.productId);
      this.single = selection.length !== 1;
      this.multiple = selection.length === 0;
    },
addSkuField() {
  this.form.skus.push({
    skuId: null,
    color: null,
    size: null,
    oldPrice: 0,
    salePrice: 0,
    costPrice: 0,
    stock: 0,
    status: 1,
    remark: ''
  });
},

removeSkuField(index) {
  this.$confirm('确定删除此SKU？', '提示', { type: 'warning' })
    .then(() => {
      this.form.skus.splice(index, 1);
    }).catch(() => {});
},

clearSkus() {
  this.$confirm('确定清空所有SKU？', '警告', { type: 'warning' })
    .then(() => {
      this.form.skus = [];
    }).catch(() => {});
},
   handleAdd() {
  this.reset();
  this.open = true;
  this.title = "添加商品信息（SPU）";
},

   handleUpdate(row) {
  this.reset();
  const productId = row.productId || this.ids[0];
  Promise.all([
    getProduct(productId),
    listSku({ productId }),
    listImage({ productId })
  ])
  .then(([productRes, skuRes, imageRes]) => {
    const data = productRes.data;
    this.form = {
      ...data,
      status: data.status != null ? String(data.status) : null,
      skus: (skuRes.rows || []).map(sku => ({
        ...sku,
        skuId: sku.skuId || sku.id,
        status: Number(sku.status), // ✅ 强制转为 Number
        oldPrice: Number(sku.oldPrice),
        salePrice: Number(sku.salePrice),
        costPrice: Number(sku.costPrice),
        stock: Number(sku.stock)
      })),
      images: (imageRes.rows || []).map(img => ({
        ...img,
        imageUrl: img.imageUrl || img.neturl || img.thumb // ✅ 兼容不同字段
      }))
    };
    // ✅ 同步 uploadFileList
    this.uploadFileList = this.form.images.map(img => ({
      name: 'image.jpg',
      url: img.imageUrl
    }));
    this.open = true;
    this.title = "修改商品信息（SPU）";
  })
  .catch(err => {
    this.$modal.msgError("获取商品及关联数据失败");
    console.error(err);
  });
},
    // 提交表单
    submitForm() {
  this.$refs.form.validate(valid => {
    if (!valid) return;

    const { productId, skus, images, ...spuData } = this.form;

    // 构造提交数据
    const submitData = {
      ...spuData,
      productId: productId || undefined,
      skus: skus.map(sku => ({
        ...sku,
        productId: productId || undefined,
        skuId: sku.skuId || undefined
      })),
      images: images.map(img => ({
        ...img,
        productId: productId || undefined,
        imageId: img.imageId || undefined
      }))
    };

    // 调用 API
    if (productId) {
      updateProduct(submitData).then(() => {
        this.$modal.msgSuccess("修改成功");
        this.open = false;
        this.getList();
      }).catch(err => {
        this.$modal.msgError("修改失败：" + err.message);
      });
    } else {
      addProduct(submitData).then(() => {
        this.$modal.msgSuccess("新增成功");
        this.open = false;
        this.getList();
      }).catch(err => {
        this.$modal.msgError("新增失败：" + err.message);
      });
    }
  });
},

    // 删除
    handleDelete(row) {
      const productIds = row.productId || this.ids;
      this.$modal.confirm(`是否确认删除编号为 "${productIds}" 的商品信息？`)
        .then(() => delProduct(productIds))
        .then(() => {
          this.getList();
          this.$modal.msgSuccess("删除成功");
        })
        .catch(() => {});
    },
// SKU 表格选择
handleSkuSelectionChange(selection) {
  this.selectedSkus = selection;
},

// 图片表格选择
handleImageSelectionChange(selection) {
  this.selectedImages = selection;
},

// 新增 SKU 行
addSkuRow() {
  this.form.skus.push({
    skuId: null,
    color: null,
    size: null,
    oldPrice: 0,
    salePrice: 0,
    costPrice: 0,
    stock: 0,
    status: 1,
    remark: ''
  });
},

// 删除选中 SKU
deleteSelectedSkus() {
  this.$confirm(`确定删除 ${this.selectedSkus.length} 条SKU？`, '警告', {
    type: 'warning'
  }).then(() => {
    const ids = new Set(this.selectedSkus.map(s => s.skuId));
    this.form.skus = this.form.skus.filter(s => !ids.has(s.skuId));
    this.selectedSkus = [];
  }).catch(() => {});
},
handleImageUploadSuccess(res, file) {
  console.log('上传响应:', res);

  // ✅ 修改判断：不再依赖 res.data，而是直接判断 res.url
  if (res.code === 200 && res.url) {
    const imageUrl = res.url; // 直接使用 res.url

    // 添加到业务数据
    this.form.images.push({
      imageId: null,
      imageUrl: imageUrl,
      remark: ''
    });

    // 添加到 uploadFileList 显示缩略图
    this.uploadFileList.push({
      uid: file.uid,
      name: file.name || res.originalFilename || 'image.jpg',
      url: imageUrl
    });

    this.$message.success('上传成功');
  } else {
    this.$message.error('上传失败：' + (res.msg || '未知错误'));
  }
},
// 删除上传文件
handleImageRemove(file) {
  // 从 form.images 中移除
  const url = file.response?.data?.url || file.url;
  if (url) {
    this.form.images = this.form.images.filter(img => img.imageUrl !== url);
  }
  // 从 uploadFileList 中移除
  this.uploadFileList = this.uploadFileList.filter(f => f.uid !== file.uid);
},

// 图片预览（el-upload 内置）
handlePictureCardPreview(file) {
  this.imagePreviewUrl = file.url;
  this.imagePreviewVisible = true;
},
// 新增图片行
addImageRow() {
  this.form.images.push({
    imageId: null,
    imageUrl: '',
    remark: ''
  });
},

// 删除选中图片
deleteSelectedImages() {
  this.$confirm(`确定删除 ${this.selectedImages.length} 张图片？`, '警告', {
    type: 'warning'
  }).then(() => {
    const ids = new Set(this.selectedImages.map(i => i.imageId));
    this.form.images = this.form.images.filter(i => !ids.has(i.imageId));
    this.selectedImages = [];
  }).catch(() => {});
},

// 图片加载失败（Tab 内）
handleImageErrorInTab(event) {
  event.target.src = this.defaultImg;
},
    // 导出
    handleExport() {
      this.download('mall/product/export', { ...this.queryParams }, `product_${new Date().getTime()}.xlsx`);
    }
  }
};
</script>