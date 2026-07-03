<template>
    <p>
        <a-space>
            <a-date-picker v-model:value="params.date" valueFormat="YYYY-MM-DD" placeholder="请选择日期" />
            <station-select v-model="params.start" width="200px"></station-select>
            <station-select v-model="params.end" width="200px"></station-select>
            <a-button type="primary" @click="handleQuery()">查找</a-button>
        </a-space>
    </p>
    <a-table :dataSource="dailyTrainTickets"
           :columns="columns"
           :pagination="pagination"
           @change="handleTableChange"
           :loading="loading">
    <template #bodyCell="{ column, record }">
      <template v-if="column.dataIndex === 'operation'">
      </template>
      <template v-else-if="column.dataIndex === 'station'">
        {{record.start}}<br/>
        {{record.end}}
      </template>
      <template v-else-if="column.dataIndex === 'time'">
        {{record.startTime}}<br/>
        {{record.endTime}}
      </template>
      <template v-else-if="column.dataIndex === 'duration'">
        {{calDuration(record.startTime, record.endTime)}}<br/>
        <div v-if="record.startTime.replaceAll(':', '') >= record.endTime.replaceAll(':', '')">
          次日到达
        </div>
        <div v-else>
          当日到达
        </div>
      </template>
      <template v-else-if="column.dataIndex === 'ydz'">
        <div v-if="record.ydz >= 0">
          {{record.ydz}}<br/>
          {{record.ydzPrice}}￥
        </div>
        <div v-else>
          --
        </div>
      </template>
      <template v-else-if="column.dataIndex === 'edz'">
        <div v-if="record.edz >= 0">
          {{record.edz}}<br/>
          {{record.edzPrice}}￥
        </div>
        <div v-else>
          --
        </div>
      </template>
      <template v-else-if="column.dataIndex === 'rw'">
        <div v-if="record.rw >= 0">
          {{record.rw}}<br/>
          {{record.rwPrice}}￥
        </div>
        <div v-else>
          --
        </div>
      </template>
      <template v-else-if="column.dataIndex === 'yw'">
        <div v-if="record.yw >= 0">
          {{record.yw}}<br/>
          {{record.ywPrice}}￥
        </div>
        <div v-else>
          --
        </div>
      </template>
    </template>
  </a-table>
      
</template>

<script setup>
import {defineComponent, ref, onMounted,reactive} from 'vue';
import {notification} from "ant-design-vue";
import request from "@/axios/request";
import StationSelect from '@/components/StationSelect.vue';
import dayjs from "dayjs";
import { isEmpty, cloneDeep } from "lodash";
import { SessionStorage, SESSION_TICKET_ADMIN_PARAMS } from "@/utils/sessionStorage";

const visible = ref(false);
let dailyTrainTicket = ref({
    id: undefined,
    date: undefined,
    trainCode: undefined,
    start: undefined,
    startPinyin: undefined,
    startTime: undefined,
    startIndex: undefined,
    end: undefined,
    endPinyin: undefined,
    endTime: undefined,
    endIndex: undefined,
    ydz: undefined,
    ydzPrice: undefined,
    edz: undefined,
    edzPrice: undefined,
    rw: undefined,
    rwPrice: undefined,
    yw: undefined,
    ywPrice: undefined,
    createTime: undefined,
    updateTime: undefined,
});
const dailyTrainTickets = ref([]);
// 分页的三个属性名是固定的
const pagination = ref({
    total: 0,
    current: 1,
    pageSize: 10,
    showSizeChanger: true,
    pageSizeOptions: ['10', '20', '50', '100'],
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
      title: '车站',
      dataIndex: 'station',
    },
    {
      title: '时间',
      dataIndex: 'time',
    },
    {
      title: '历时',
      dataIndex: 'duration',
    },
      {
      title: '一等座',
      dataIndex: 'ydz',
      key: 'ydz',
    },
     {
      title: '二等座',
      dataIndex: 'edz',
      key: 'edz',
    },
    {
      title: '软卧',
      dataIndex: 'rw',
      key: 'rw',
    },
     {
      title: '硬卧',
      dataIndex: 'yw',
      key: 'yw',
    },
];

const params = reactive({
    date: "",
    start: "",
    end: "",
});
const handleQuery = (param) => {
  if (isEmpty(params.date)) {
    notification.error({ description: "请选择日期" });
    return;
  }
  if (isEmpty(params.start)) {
    notification.error({ description: "请选择出发站" });
    return;
  }
  if (isEmpty(params.end)) {
    notification.error({ description: "请选择到达站" });
    return;
  }
  const date = params.date ? dayjs(params.date).format("YYYY-MM-DD") : null;
  if (!param) {
    param = {
      page: 1,
      pageSize: pagination.value.pageSize,
    };
  }
  params.date = date;
  SessionStorage.set(SESSION_TICKET_ADMIN_PARAMS, cloneDeep(params));
  loading.value = true;
  request
    .get("/business/admin/dailyTrainTicket/page", {
      params: {
        date: date,
        start: params.start,
        end: params.end,
        page: param.page,
        pageSize: param.pageSize,
      },
    })
    .then((response) => {
      loading.value = false;
      if(response.data.code === 0){
        params.date = null;
        params.start = null;
        params.end = null;
        dailyTrainTickets.value = [];
        sessionStorage.removeItem(SESSION_TICKET_ADMIN_PARAMS);
        //显示错误信息
        notification.error({description: response.data.message});
      }
      if(response.data.code === 1) {
        var data = response.data.data;
        dailyTrainTickets.value = data.records;
        pagination.value.current = param.page;
        pagination.value.total = data.total;
      } 
    });
};

const handleTableChange = (page) => {
    pagination.value.current = page.current;
    pagination.value.pageSize = page.pageSize;
    handleQuery({
        page: page.current,
        pageSize: page.pageSize
    });
};

onMounted(() => {
    const saved = SessionStorage.get(SESSION_TICKET_ADMIN_PARAMS);
    if (saved && typeof saved === "object") {
      Object.assign(params, saved);
    }
    handleQuery({
        page: 1,
        pageSize: pagination.value.pageSize
    });
});
 const calDuration = (startTime, endTime) => {
      let diff = dayjs(endTime, 'HH:mm:ss').diff(dayjs(startTime, 'HH:mm:ss'), 'seconds');
      return dayjs('00:00:00', 'HH:mm:ss').second(diff).format('HH:mm:ss');
    };
</script>