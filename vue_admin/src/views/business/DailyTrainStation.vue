<template>
    <p>
        <a-space>
            <a-date-picker v-model:value="params.date" valueFormat="YYYY-MM-DD" placeholder="请选择日期" />
            <train-select v-model="params.code" width="200px"></train-select>
            <a-button type="primary" @click="handleQuery()">查找</a-button>
            <a-button type="primary" @click="onAdd">新增</a-button>
        </a-space>
    </p>
    <a-table :dataSource="dailyTrainStations"
             :columns="columns"
             :pagination="pagination"
             @change="handleTableChange"
             :loading="loading">
        <template #bodyCell="{ column, record }">
            <template v-if="column.dataIndex === 'operation'">
                    <a-space>
                        <a-popconfirm
                                title="删除后不可恢复，确认删除?"
                                @confirm="onDelete(record)"
                                ok-text="确认" cancel-text="取消">
                            <a style="color: red">删除</a>
                        </a-popconfirm>
                        <a @click="onEdit(record)">编辑</a>
                    </a-space>
            </template>
        </template>
    </a-table>
        <a-modal v-model:visible="visible" title="每日车站" @ok="handleOk"
                 ok-text="确认" cancel-text="取消">
            <a-form :model="dailyTrainStation" :label-col="{span: 4}" :wrapper-col="{ span: 20 }">
                        <a-form-item label="日期">
                                    <a-date-picker v-model:value="dailyTrainStation.date" valueFormat="YYYY-MM-DD"
                                                   placeholder="请选择日期"/>
                        </a-form-item>
                        <a-form-item label="车次编号">
                                <train-select v-model="dailyTrainStation.trainCode" @change="onChangeCode" width="390px"></train-select>
                        </a-form-item>
                        <a-form-item label="站序">
                                <a-input v-model:value="dailyTrainStation.index"/>
                        </a-form-item>
                        <a-form-item label="站名">
                               <station-select v-model="dailyTrainStation.name"></station-select>
                        </a-form-item>
                        <a-form-item label="站名拼音">
                                <a-input v-model:value="dailyTrainStation.namePinyin" disabled/>
                        </a-form-item>
                        <a-form-item label="进站时间">
                                    <a-time-picker v-model:value="dailyTrainStation.inTime" valueFormat="HH:mm:ss"
                                                   placeholder="请选择时间"/>
                        </a-form-item>
                        <a-form-item label="出站时间">
                                    <a-time-picker v-model:value="dailyTrainStation.outTime" valueFormat="HH:mm:ss"
                                                   placeholder="请选择时间"/>
                        </a-form-item>
                        <a-form-item label="停站时长">
                                    <a-time-picker v-model:value="dailyTrainStation.stopTime" valueFormat="HH:mm:ss"
                                                   placeholder="请选择时间" disabled/>
                        </a-form-item>
                        <a-form-item label="里程（公里）">
                                <a-input v-model:value="dailyTrainStation.km"/>
                        </a-form-item>
            </a-form>
        </a-modal>
</template>

<script setup>
import {defineComponent, ref, onMounted,watch,watchEffect} from 'vue';
import {notification} from "ant-design-vue";
import request from "@/axios/request";
import TrainSelect from '@/components/TrainSelect.vue';
import StationSelect from '@/components/StationSelect.vue';
import { cloneDeep } from 'lodash';
import {pinyin} from "pinyin-pro";
import dayjs from "dayjs";

const visible = ref(false);
let dailyTrainStation = ref({
    id: undefined,
    date: undefined,
    trainCode: undefined,
    index: undefined,
    name: undefined,
    namePinyin: undefined,
    inTime: undefined,
    outTime: undefined,
    stopTime: undefined,
    km: undefined,
    createTime: undefined,
    updateTime: undefined,
});
const dailyTrainStations = ref([]);
// 分页的三个属性名是固定的
const pagination = ref({
    total: 0,
    current: 1,
    pageSize: 10,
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
        title: '站序',
        dataIndex: 'index',
        key: 'index',
    },
    {
        title: '站名',
        dataIndex: 'name',
        key: 'name',
    },
    {
        title: '站名拼音',
        dataIndex: 'namePinyin',
        key: 'namePinyin',
    },
    {
        title: '进站时间',
        dataIndex: 'inTime',
        key: 'inTime',
    },
    {
        title: '出站时间',
        dataIndex: 'outTime',
        key: 'outTime',
    },
    {
        title: '停站时长',
        dataIndex: 'stopTime',
        key: 'stopTime',
    },
    {
        title: '里程（公里）',
        dataIndex: 'km',
        key: 'km',
    },
    {
        title: '操作',
        dataIndex: 'operation'
    }
];

const params = ref({
    date: undefined,
    code: undefined,
});

watch(()=> dailyTrainStation.value.name, ()=>{
    if(dailyTrainStation.value.name !== "" && dailyTrainStation.value.name != undefined){
        dailyTrainStation.value.namePinyin = pinyin(dailyTrainStation.value.name, {toneType: "none"}).replaceAll(" ", "");
    }
});

watchEffect(() => {
  if (!dailyTrainStation.value.inTime || !dailyTrainStation.value.outTime) return;

  const diff = dayjs(dailyTrainStation.value.outTime, 'HH:mm:ss')
              .diff(dayjs(dailyTrainStation.value.inTime, 'HH:mm:ss'), 'seconds');
  
  dailyTrainStation.value.stopTime = dayjs('00:00:00', 'HH:mm:ss')
                              .second(diff)
                              .format('HH:mm:ss');
});
const onAdd = () => {
    dailyTrainStation.value = {};
    visible.value = true;
};

const onEdit = (record) => {
    dailyTrainStation.value = JSON.parse(JSON.stringify(record));
    visible.value = true;
};

const onDelete = (record) => {
   request.delete("/business/admin/dailyTrainStation/delete/" + record.id).then((response) => {
        const data = response.data;
        if (data.code === 1) {
            notification.success({description: "删除成功！"});
            handleQuery({
                page: pagination.value.current,
                pageSize: pagination.value.pageSize,
            });
        } else {
            notification.error({description: data.message});
        }
    });
};

const handleOk = () => {
    request.post("/business/admin/dailyTrainStation/save", dailyTrainStation.value).then((response) => {
        let data = response.data;
        if (data.code === 1) {
            notification.success({description: "保存成功！"});
            visible.value = false;
            handleQuery({
                page: pagination.value.current,
                pageSize: pagination.value.pageSize
            });
        } else {
            notification.error({description: data.message});
        }
    });
};

const handleQuery = (param) => {
    if (!param) {
        param = {
            page: 1,
            pageSize: pagination.value.pageSize
        };
    }
    loading.value = true;
    request.get("/business/admin/dailyTrainStation/page", {
        params: {
            date: params.value.date,
            code: params.value.code,
            page: param.page,
            pageSize: param.pageSize
        }
    }).then((response) => {
        loading.value = false;
        let data = response.data;
        if (data.code === 1) {
            dailyTrainStations.value = data.data.records;
            // 设置分页控件的值
            pagination.value.current = param.page;
            pagination.value.total = data.data.total;
        } else {
            notification.error({description: data.message});
        }
    });
};

const handleTableChange = (pagination) => {
    // console.log("看看自带的分页参数都有啥：" + pagination);
    handleQuery({
        page: pagination.current,
        pageSize: pagination.pageSize
    });
};

onMounted(() => {
    handleQuery({
        page: 1,
        pageSize: pagination.value.pageSize
    });
});
</script>