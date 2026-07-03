<template>
    <p>
        <a-space>
            <train-select v-model="params.trainCode" width="200px"></train-select>
            <a-button type="primary" @click="handleQuery()">查找</a-button>
        </a-space>
    </p>
   <a-table :dataSource="dailyTrainSeats"
             :columns="columns"
             :pagination="pagination"
             @change="handleTableChange"
             :loading="loading">
              <template #bodyCell="{ column, record }">
      <template v-if="column.dataIndex === 'operation'">
      </template>
      <template v-else-if="column.dataIndex === 'col'">
        <span v-for="item in SEAT_COL_ARRAY" :key="item.code">
          <span v-if="item.code === record.col && item.type === record.seatType">
            {{item.desc}}
          </span>
        </span>
      </template>
      <template v-else-if="column.dataIndex === 'seatType'">
        <span v-for="item in SEAT_TYPE_ARRAY" :key="item.code">
          <span v-if="item.code === record.seatType">
            {{item.desc}}
          </span>
        </span>
      </template>
    </template>
    </a-table>
</template>       

<script setup>
import {defineComponent, ref, onMounted} from 'vue';
import {notification} from "ant-design-vue";
import request from "@/axios/request";
import TrainSelect from "@/components/TrainSelect.vue";

const SEAT_COL_ARRAY = window.SEAT_COL_ARRAY;
const SEAT_TYPE_ARRAY = window.SEAT_TYPE_ARRAY;
const visible = ref(false);
let dailyTrainSeat = ref({
    id: undefined,
    date: undefined,
    trainCode: undefined,
    carriageIndex: undefined,
    row: undefined,
    col: undefined,
    seatType: undefined,
    carriageSeatIndex: undefined,
    sell: undefined,
    createTime: undefined,
    updateTime: undefined,
});
const dailyTrainSeats = ref([]);
// 分页的三个属性名是固定的
const pagination = ref({
  total: 0,
  current: 1,
  pageSize: 10,
  showSizeChanger: true,                // 显示每页条数切换
  pageSizeOptions: ['10', '20', '50', '100'], // 可选条数
});
let loading = ref(false);
const columns = [
    {
        title: '日期',
        dataIndex: 'date',
        key: 'date',
    },
    {
        title: '车次编号',
        dataIndex: 'trainCode',
        key: 'trainCode',
    },
    {
        title: '箱序',
        dataIndex: 'carriageIndex',
        key: 'carriageIndex',
    },
    {
        title: '排号',
        dataIndex: 'row',
        key: 'row',
    },
    {
        title: '列号',
        dataIndex: 'col',
        key: 'col',
    },
    {
        title: '座位类型',
        dataIndex: 'seatType',
        key: 'seatType',
    },
    {
        title: '同车箱座序',
        dataIndex: 'carriageSeatIndex',
        key: 'carriageSeatIndex',
    },
    {
        title: '售卖情况',
        dataIndex: 'sell',
        key: 'sell',
    },

];

const params = ref({
    trainCode: undefined,
});

const handleQuery = (param) => {
    if (!param) {
        param = {
            page: 1,
            pageSize: pagination.value.pageSize
        };
    }
    loading.value = true;
    request.get("/business/admin/dailyTrainSeat/page", {
        params: {
            trainCode: params.value.trainCode,
            page: param.page,
            pageSize: param.pageSize
        }
    }).then((response) => {
        console.log("查询到的数据",response.data.data.records);
        loading.value = false;
        let data = response.data;
        if (data.code === 1) {
            dailyTrainSeats.value = data.data.records;
            // 设置分页控件的值
            pagination.value.current = param.page;
            pagination.value.total = data.data.total;
        } else {
            notification.error({description: data.message});
        }
    });
};

const handleTableChange = (page) => {
  // 更新分页参数
  pagination.value.current = page.current;
  pagination.value.pageSize = page.pageSize;

  // 重新查询
  handleQuery({
    page: page.current,
    pageSize: page.pageSize
  });
};

onMounted(() => {
    handleQuery({
        page: 1,
        pageSize: pagination.value.pageSize
    });
});
</script>