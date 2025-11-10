<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="用户名称" prop="nickName">
        <el-input style="width: 130px;" v-model="queryParams.nickName" placeholder="请输入用户名称" clearable
          @keyup.enter.native="handleQuery" />
      </el-form-item>

      <el-form-item label="下单时间" prop="orderTime">
        <el-date-picker v-model="queryParams.orderTime" type="datetimerange" range-separator="至"
          start-placeholder="开始时间" end-placeholder="结束时间" value-format="yyyy-MM-dd HH:mm:ss"
          :picker-options="pickerOptions" clearable />
      </el-form-item>

      <el-form-item label="快递单号" prop="deliverNumber">
        <el-input v-model="queryParams.deliverNumber" placeholder="请输入快递单号" clearable
          @keyup.enter.native="handleQuery" />
      </el-form-item>

      <el-form-item label="订单状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择订单状态" clearable>
          <el-option v-for="dict in dict.type.mall_order_status" :key="dict.value" :label="dict.label"
            :value="dict.value" />
        </el-select>
      </el-form-item>

      <el-form-item style="float: right; ">
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['mall:order:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"
          v-hasPermi="['mall:order:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange"
      @sort-change="handleSortChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="订单编号" align="center" prop="orderNumber" width="180" sortable="custom" />
      <el-table-column label="用户名称" align="center" prop="nickName" />
      <el-table-column label="总数量" align="center" prop="totalCount" />
      <el-table-column label="总金额" align="center" prop="totalAmount" />
      <el-table-column label="下单时间" align="center" prop="orderTime" width="130" sortable="custom">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.orderTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="收货地址" align="center" width="200px">
        <template #default="scope">
          {{ scope.row.region }} {{ scope.row.detailAddress }}
        </template>
      </el-table-column>
      <el-table-column label="订单状态" align="center" prop="status">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.mall_order_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <!-- 初始丑陋版 -->
      <!--      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="180">
        <template #default="scope">
          <el-button size="mini" type="text" icon="el-icon-truck" @click="handleDeliver(scope.row)"
            v-hasPermi="['mall:order:deliver']"
            :style="{ visibility: scope.row.status === 1 ? 'visible' : 'hidden' }">发货</el-button>
          <el-button size="mini" type="text" icon="el-icon-edit-outline" @click="handleReview(scope.row)"
          v-hasPermi="['mall:review:view']"
          :style="{ visibility: scope.row.status === 3 ? 'visible' : 'hidden' }">评价</el-button>

    <el-button size="mini" type="text" icon="el-icon-view" @click="handleDetail(scope.row)">查看详情</el-button>
        </template>
      </el-table-column> -->
      <!-- 上下排列 -->
      <!--      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="180">
        <template #default="scope">
          <div style="display: flex; flex-direction: column; align-items: center; gap: 5px;">
            <el-button size="mini" type="text" icon="el-icon-truck" @click="handleDeliver(scope.row)"
              v-hasPermi="['mall:order:deliver']"
              v-if="scope.row.status === 1">发货</el-button>

            <el-button size="mini" type="text" icon="el-icon-edit-outline" @click="handleReview(scope.row)"
              v-hasPermi="['mall:review:view']"
              v-if="scope.row.status === 3">查看评价</el-button>

            <el-button size="mini" type="text" icon="el-icon-view" @click="handleDetail(scope.row)">查看详情</el-button>
          </div>
        </template>
      </el-table-column> -->


      <!-- 并列 发货 评价 详情 -->
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="180">
        <template #default="scope">
          <span style="white-space: nowrap;">
            <el-button size="mini" type="text" icon="el-icon-truck" @click="handleDeliver(scope.row)"
              v-hasPermi="['mall:order:deliver']" v-if="scope.row.status === 1">发货</el-button>

            <el-button size="mini" type="text" icon="el-icon-view" @click="handleReview(scope.row)"
              v-hasPermi="['mall:review:view']" v-if="scope.row.status === 4">评价</el-button>

            <el-button size="mini" type="text" icon="el-icon-view" @click="handleDetail(scope.row)">详情</el-button>
          </span>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <!-- 发货对话框 -->
    <el-dialog title="发货" :visible.sync="deliverDialogVisible" width="600px" append-to-body @close="closeDeliverDialog">
      <el-descriptions :column="2" border size="small" style="margin-bottom: 20px;">
        <el-descriptions-item label="订单编号">{{ deliverOrderInfo.orderNumber }}</el-descriptions-item>
        <el-descriptions-item label="用户昵称">{{ deliverOrderInfo.nickName }}</el-descriptions-item>
        <el-descriptions-item label="总数量">{{ deliverOrderInfo.totalCount }}</el-descriptions-item>
        <el-descriptions-item label="总金额">{{ deliverOrderInfo.totalAmount }} 元</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ parseTime(deliverOrderInfo.orderTime) }}</el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ deliverOrderInfo.paymentMethod }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">
          {{ deliverOrderInfo.region }} {{ deliverOrderInfo.detailAddress }}
        </el-descriptions-item>
      </el-descriptions>

      <el-form ref="deliverForm" :model="deliverForm" :rules="deliverRules" label-width="100px">
        <el-form-item label="快递单号" prop="deliverNumber">
          <el-input v-model="deliverForm.deliverNumber" placeholder="请输入快递单号" />
        </el-form-item>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitDeliver">确 定</el-button>
        <el-button @click="closeDeliverDialog">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 订单详情对话框 -->
    <el-dialog title="订单详情" :visible.sync="detailDialogVisible" width="1000px" append-to-body
      @close="closeDetailDialog">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ detailData.orderNumber }}</el-descriptions-item>
        <el-descriptions-item label="用户昵称">{{ detailData.nickName }}</el-descriptions-item>
        <el-descriptions-item label="总数量">{{ detailData.totalCount }}</el-descriptions-item>
        <el-descriptions-item label="总金额">{{ detailData.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="发货人">{{ detailData.updateBy }}</el-descriptions-item>
        <!-- 在订单详情对话框中修改时间显示 -->
        <el-descriptions-item
          label="下单时间">{{ parseTime(detailData.orderTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</el-descriptions-item>
        <el-descriptions-item
          label="支付时间">{{ parseTime(detailData.paymentTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</el-descriptions-item>
        <el-descriptions-item
          label="发货时间">{{ parseTime(detailData.sendTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</el-descriptions-item>
        <el-descriptions-item label="快递单号">{{ detailData.deliverNumber || '—' }}</el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ detailData.paymentMethod }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <dict-tag :options="dict.type.mall_order_status" :value="detailData.status" />
        </el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">
          {{ detailData.region }} {{ detailData.detailAddress }}
        </el-descriptions-item>
      </el-descriptions>

      <div style="margin-top: 20px;">
        <h3 style="margin-bottom: 15px; color: #409EFF;">订单明细</h3>
        <div v-for="(item) in orderDetails" :key="item.detailId" class="order-detail-item">
          <el-descriptions :column="4" border size="small">
            <el-descriptions-item label="商品名称" :span="2">
              <div style="display: flex; align-items: center;">
                <el-image :src="item.neturl" fit="cover" style="width: 50px; height: 50px; margin-right: 10px;"
                  :preview-src-list="[item.neturl]" />
                <div>
                  <div style="font-weight: 500;">{{ item.productName }}</div>
                  <div style="font-size: 12px; color: #909399; margin-top: 4px;">{{ item.description }}</div>
                </div>
              </div>
            </el-descriptions-item>

            <el-descriptions-item label="规格信息">
              <div style="line-height: 1.4;">
                <div>SKU: {{ item.skuId }}</div>
                <div>
                  <dict-tag :options="dict.type.mall_product_color" :value="item.color" size="small" />
                  <dict-tag :options="dict.type.mall_product_size" :value="item.size" size="small"
                    style="margin-left: 5px;" />
                </div>
              </div>
            </el-descriptions-item>

            <el-descriptions-item label="价格信息">
              <div style="line-height: 1.4;">
                <div>单价: {{ formatPriceCell(item.price) }}</div>
                <div>售价: {{ formatPriceCell(item.salePrice) }}</div>
                <div>数量: {{ item.count }}</div>
                <div style="font-weight: 500; color: #F56C6C;">小计: {{ formatPriceCell(item.amount) }}</div>
              </div>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 空数据状态 -->
        <div v-if="orderDetails.length === 0" class="no-data">
          <el-empty description="暂无订单明细数据" :image-size="80"></el-empty>
        </div>
      </div>
    </el-dialog>



    <!-- 评价对话框 -->
    <el-dialog title="评价详情" :visible.sync="reviewDialogVisible" width="600px" append-to-body @close="closeReviewDialog">
      <div v-if="reviewList.length === 0" class="no-data">
        <el-empty description="暂无评价记录" :image-size="80"></el-empty>
      </div>

      <div v-else>
        <el-descriptions :column="1" border size="small" v-for="(item) in reviewList" :key="item.reviewId">
          <el-descriptions-item label="用户昵称">{{ item.nickName }}</el-descriptions-item>
          <el-descriptions-item label="订单编号">{{ item.orderNumber }}</el-descriptions-item>
          <el-descriptions-item label="评分">
            <el-rate v-model="item.rating" disabled show-score text-color="#ff9900" score-template="{value}">
            </el-rate>
          </el-descriptions-item>
          <el-descriptions-item label="评价内容">{{ item.content || '暂无内容' }}</el-descriptions-item>
          <el-descriptions-item label="评价时间">
            {{ parseTime(item.reviewTime, '{y}-{m}-{d} {h}:{i}') }}
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="closeReviewDialog">确 定</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
  import {
    listOrder,
    getOrder,
    delOrder,
    addOrder,
    updateOrder
  } from "@/api/mall/order";
  import {
    listDetailByOrderId
  } from "@/api/mall/detail";
  import {
    listReviewByOrderId,
  } from "@/api/mall/review";

  export default {
    name: "Order",
    dicts: ['mall_order_status', 'mall_product_color', 'mall_product_size'],
    data() {
      return {
        loading: true,
        ids: [],
        single: true,
        multiple: true,
        showSearch: true,
        total: 0,
        orderList: [],
        orderDetails: [],
        reviewDialogVisible: false,
        reviewList: [], // 存储评价数据
        reviewInfo: {}, // 单条评价详情
        title: "",
        open: false,
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          orderNumber: null,
          userId: null,
          nickName: null,
          totalAmount: null,
          orderTime: [],
          deliverNumber: null,
          status: null,
          sort: 'orderTime',
          order: 'desc'
        },
        pickerOptions: {
          shortcuts: [{
              text: '最近一周',
              onClick(picker) {
                const end = new Date();
                const start = new Date();
                start.setTime(start.getTime() - 3600 * 1000 * 24 * 7);
                picker.$emit('pick', [start, end]);
              }
            },
            {
              text: '最近一个月',
              onClick(picker) {
                const end = new Date();
                const start = new Date();
                start.setTime(start.getTime() - 3600 * 1000 * 24 * 30);
                picker.$emit('pick', [start, end]);
              }
            },
            {
              text: '最近三个月',
              onClick(picker) {
                const end = new Date();
                const start = new Date();
                start.setTime(start.getTime() - 3600 * 1000 * 24 * 90);
                picker.$emit('pick', [start, end]);
              }
            }
          ]
        },
        deliverDialogVisible: false,
        deliverForm: {
          orderId: null,
          sendTime: null,
          deliverNumber: null
        },
        deliverOrderInfo: {},
        deliverRules: {
          deliverNumber: [{
              required: true,
              message: '请输入快递单号',
              trigger: 'blur'
            },
            {
              min: 5,
              message: '快递单号长度不能少于5个字符',
              trigger: 'blur'
            }

          ]

        },
        detailDialogVisible: false,
        detailData: {},
        form: {},
        rules: {
          totalAmount: [{
            required: true,
            message: "总金额不能为空",
            trigger: "blur"
          }],
          orderTime: [{
            required: true,
            message: "下单时间不能为空",
            trigger: "blur"
          }],
          addressId: [{
            required: true,
            message: "收货地址不能为空",
            trigger: "blur"
          }],
          paymentMethod: [{
            required: true,
            message: "支付方式不能为空",
            trigger: "blur"
          }],
          status: [{
            required: true,
            message: "订单状态不能为空",
            trigger: "blur"
          }],
        }
      };
    },
    created() {
      this.getList();
    },
    methods: {
      /** 查询订单主列表 */
      getList() {
        this.loading = true;


        // 构建查询参数（扁平结构）
        const params = {
          pageNum: this.queryParams.pageNum,
          pageSize: this.queryParams.pageSize,
          nickName: this.queryParams.nickName,
          deliverNumber: this.queryParams.deliverNumber,
          status: this.queryParams.status,
          sort: this.queryParams.sort || 'orderTime',
          order: this.queryParams.order || 'desc'
        };

        // 处理时间范围：拆分为 beginOrderTime / endOrderTime
        if (this.queryParams.orderTime && this.queryParams.orderTime.length === 2) {
          params.beginOrderTime = this.queryParams.orderTime[0];
          params.endOrderTime = this.queryParams.orderTime[1];
        }

        // 注意：不要引入 params.params，除非后端 API 明确要求嵌套

        listOrder(params)
          .then(response => {
            this.orderList = response.rows;
            this.total = response.total;
            this.loading = false;
          })
          .catch(() => {
            this.loading = false;
          });
        console.log('query params:', params);
      },

      cancel() {
        this.open = false;
        this.reset();
      },

      reset() {
        this.form = {
          orderId: null,
          orderNumber: null,
          userId: null,
          totalCount: null,
          totalAmount: null,
          orderTime: null,
          sendTime: null,
          deliverNumber: null,
          addressId: null,
          paymentMethod: null,
          paymentTime: null,
          status: 0,
          delFlag: "0",
          createBy: null,
          createTime: null,
          updateBy: null,
          updateTime: null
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
        this.queryParams.orderTime = [];
        this.handleQuery();
      },

      handleSortChange({
        prop,
        order
      }) {
        if (!prop) {
          this.queryParams.sort = 'orderTime';
          this.queryParams.order = 'desc';
        } else {
          this.queryParams.sort = prop;
          this.queryParams.order = order === 'ascending' ? 'asc' : 'desc';
        }
        this.getList();
      },

      handleSelectionChange(selection) {
        this.ids = selection.map(item => item.orderId)
        this.single = selection.length !== 1
        this.multiple = !selection.length
      },

      handleAdd() {
        this.reset();
        this.open = true;
        this.title = "添加订单主";
      },

      handleUpdate(row) {
        this.reset();
        const orderId = row.orderId || this.ids
        getOrder(orderId).then(response => {
          this.form = response.data;
          this.open = true;
          this.title = "修改订单主";
        });
      },

      submitForm() {
        this.$refs["form"].validate(valid => {
          if (valid) {
            if (this.form.orderId != null) {
              updateOrder(this.form).then(response => {
                this.$modal.msgSuccess("修改成功");
                this.open = false;
                this.getList();
              });
            } else {
              addOrder(this.form).then(response => {
                this.$modal.msgSuccess("新增成功");
                this.open = false;
                this.getList();
              });
            }
          }
        });
      },

      /** 删除按钮操作 */
      handleDelete(row) {
        const orderIds = row.orderId || this.ids;
        this.$modal.confirm('是否确认删除订单主编号为"' + orderIds + '"的数据项？').then(function() {
          return delOrder(orderIds);
        }).then(() => {
          this.getList();
          this.$modal.msgSuccess("删除成功");
        }).catch(() => {});
      },

      // 打开发货弹窗
      handleDeliver(row) {
        this.deliverForm = {
          orderId: row.orderId,
          sendTime: row.sendTime || null,
          deliverNumber: row.deliverNumber || null
        };
        this.deliverOrderInfo = {
          orderNumber: row.orderNumber,
          nickName: row.nickName,
          totalCount: row.totalCount,
          updateBy: row.updateBy,
          totalAmount: row.totalAmount,
          region: row.region,
          detailAddress: row.detailAddress,
          paymentMethod: row.paymentMethod,
          orderTime: row.orderTime
        };
        this.deliverDialogVisible = true;
      },

      // 提交发货
      submitDeliver() {
        this.$refs['deliverForm'].validate(valid => {
          if (valid) {
            const deliverData = {
              ...this.deliverForm,
              status: 2
            };

            updateOrder(deliverData).then(response => {
              this.$modal.msgSuccess('发货成功');
              this.deliverDialogVisible = false;
              this.getList();
            });
          }
        });
      },

      /** 查询订单明细 */
      async fetchOrderDetails(orderId) {
        this.loading = true;
        try {
          const response = await listDetailByOrderId(orderId);
          this.orderDetails = response.rows || [];
        } catch (error) {
          console.error('加载订单明细失败', error);
          this.orderDetails = [];
          this.$modal.msgError("加载订单明细失败");
        } finally {
          this.loading = false;
        }
      },

      // 查看详情
      handleDetail(row) {
        this.detailData = {};
        this.orderDetails = [];

        getOrder(row.orderId).then(response => {
          this.detailData = response.data;
          this.detailDialogVisible = true;
          this.fetchOrderDetails(row.orderId);
        }).catch(err => {
          this.$modal.msgError("获取订单详情失败");
        });
      },

      closeDeliverDialog() {
        this.deliverDialogVisible = false;
        this.$refs['deliverForm'] && this.$refs['deliverForm'].resetFields();
      },

      closeDetailDialog() {
        this.detailDialogVisible = false;
      },
      closeReviewDialog() {
        this.reviewDialogVisible = false;
        this.reviewList = [];
      },
      /** 格式化价格显示（用于描述列表） */
      formatPriceCell(value) {
        return `${parseFloat(value || 0).toFixed(2)} 元`;
      },

      formatPrice(row, column, cellValue) {
        return this.formatPriceCell(cellValue);
      },
      formatSubtotal(row) {
        const total = (row.price || 0) * (row.count || 0);
        return `${total.toFixed(2)} 元`;
      },
      //订单评价对话框
      // handleReview(row) {
      //   this.reviewList = [];
      //   this.reviewDialogVisible = true;

      //   // 调用接口获取该订单的所有评价
      //   listReviewByOrderId(row.orderId).then(response => {
      //     this.reviewList = response.rows || [];

      //     // 如果有评价，取第一条（通常一条订单对应一条评价）
      //     if (this.reviewList.length > 0) {
      //       const review = this.reviewList[0];
      //       // 获取用户昵称（关联 sys_user）
      //       this.$nextTick(() => {
      //         this.$store.dispatch('user/getUserInfo', review.userId).then(user => {
      //           review.nickName = user.nickName || '未知用户';
      //         });
      //       });
      //     }
      //   }).catch(err => {
      //     this.$modal.msgError("获取评价失败");
      //   });
      // },
      // 订单评价对话框
      handleReview(row) {
        this.reviewList = [];
        this.reviewDialogVisible = true;

        // 调用新的接口获取该订单的所有评价
        listReviewByOrderId(row.orderId)
          .then(response => {
            this.reviewList = response.data || [];
            if (this.reviewList.length === 0) {
              this.$modal.msgWarning("该订单暂无评价");
            }
          })
          .catch(err => {
            console.error('获取评价失败', err);
            this.$modal.msgError("获取评价失败");
          });
      },
      // // 修改后的 handleReview
      // handleReview(row) {
      //   this.reviewList = [];
      //   this.reviewDialogVisible = true;

      //   listReviewByOrderId(row.orderId)
      //     .then(response => {
      //       // ✅ 假设后端已返回 nickName，直接使用
      //       this.reviewList = response.rows || [];
      //     })
      //     .catch(err => {
      //       console.error('获取评价失败', err);
      //       this.$modal.msgError("获取评价失败");
      //     });
      // },
      // // 跳转评价页面
      // handleReview(row) {
      //   // 跳转到评价页面，传参 orderId
      //   this.$router.push({
      //     path: 'views/mall/review',
      //     query: { orderId: row.orderId }
      //   });
      // },

      /** 导出按钮操作 */
      // handleExport() {
      //   const params = {
      //     ...this.queryParams,
      //     params: {}
      //   };

      //   if (params.orderTime && params.orderTime.length === 2) {
      //     params.params.beginOrderTime = params.orderTime[0];
      //     params.params.endOrderTime = params.orderTime[1];
      //   }

      //   delete params.orderTime;

      //   this.download('mall/order/export', params, `order_${new Date().getTime()}.xlsx`);
      // }
      handleExport() {
        const params = {
          pageNum: this.queryParams.pageNum,
          pageSize: this.queryParams.pageSize,
          nickName: this.queryParams.nickName,
          deliverNumber: this.queryParams.deliverNumber,
          status: this.queryParams.status,
          sort: this.queryParams.sort,
          order: this.queryParams.order
        };

        if (this.queryParams.orderTime && this.queryParams.orderTime.length === 2) {
          params.beginOrderTime = this.queryParams.orderTime[0];
          params.endOrderTime = this.queryParams.orderTime[1];
        }

        this.download('mall/order/export', params, `order_${new Date().getTime()}.xlsx`);
      }
    }
  };
</script>

<style scoped>
  .order-detail-item {
    margin-bottom: 12px;
  }

  .order-detail-item:last-child {
    margin-bottom: 0;
  }

  .no-data {
    padding: 20px 0;
    text-align: center;
    color: #909399;
  }

  /* 响应式样式 */
  @media (max-width: 768px) {
    :deep(.el-descriptions) {
      font-size: 12px;
    }
  }
</style>
