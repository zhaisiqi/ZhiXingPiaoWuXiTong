<template>
    <p>
        <a-space>
            <a-date-picker v-model:value="params.date" valueFormat="YYYY-MM-DD" placeholder="请选择日期" />
            <train-select v-model="params.code" width="200px"></train-select>
            <a-button type="primary" @click="handleQuery()">查找</a-button>
            <a-button type="primary" @click="onAdd">新增</a-button>
            <a-button type="danger" @click="onClickGenDaily">手动生成车次信息</a-button>
        </a-space>
    </p>
    <a-table :dataSource="dailyTrains" :columns="columns" :pagination="pagination" @change="handleTableChange"
        :loading="loading">
        <template #bodyCell="{ column, record }">
            <template v-if="column.dataIndex === 'operation'">
                <a-space>
                    <a-popconfirm title="删除后不可恢复，确认删除?" @confirm="onDelete(record)" ok-text="确认" cancel-text="取消">
                        <a style="color: red">删除</a>
                    </a-popconfirm>
                    <a @click="onEdit(record)">编辑</a>
                </a-space>
            </template>
            <template v-else-if="column.dataIndex === 'type'">
                <span v-for="item in TRAIN_TYPE_ARRAY" :key="item.code">
                    <span v-if="item.code === record.type">
                        {{ item.desc }}
                    </span>
                </span>
            </template>
        </template>
    </a-table>
    <a-modal v-model:visible="visible" title="每日车次" @ok="handleOk" ok-text="确认" cancel-text="取消">
        <a-form :model="dailyTrain" :label-col="{ span: 4 }" :wrapper-col="{ span: 20 }">
            <a-form-item label="日期">
                <a-date-picker v-model:value="dailyTrain.date" valueFormat="YYYY-MM-DD" placeholder="请选择日期" />
            </a-form-item>
            <a-form-item label="车次编号">
                <train-select v-model="dailyTrain.code" @change="onChangeCode" width="200px"></train-select>
            </a-form-item>
            <a-form-item label="车次类型">
                <a-select v-model:value="dailyTrain.type">
                    <a-select-option v-for="item in TRAIN_TYPE_ARRAY" :key="item.code" :value="item.code">
                        {{ item.desc }}
                    </a-select-option>
                </a-select>
            </a-form-item>
            <a-form-item label="始发站">
                <a-input v-model:value="dailyTrain.start" />
            </a-form-item>
            <a-form-item label="始发站拼音">
                <a-input v-model:value="dailyTrain.startPinyin" />
            </a-form-item>
            <a-form-item label="出发时间">
                <a-time-picker v-model:value="dailyTrain.startTime" valueFormat="HH:mm:ss" placeholder="请选择时间" />
            </a-form-item>
            <a-form-item label="终点站">
                <a-input v-model:value="dailyTrain.end" />
            </a-form-item>
            <a-form-item label="终点站拼音">
                <a-input v-model:value="dailyTrain.endPinyin" />
            </a-form-item>
            <a-form-item label="到站时间">
                <a-time-picker v-model:value="dailyTrain.endTime" valueFormat="HH:mm:ss" placeholder="请选择时间" />
            </a-form-item>
        </a-form>
    </a-modal>
    <a-modal v-model:visible="genDailyVisible" title="生成车次" @ok="handleGenDailyOk" ok-text="确认" cancel-text="取消" :confirm-loading="genDailyLoading">
        <a-form :model="genDaily" :label-col="{ span: 4 }" :wrapper-col="{ span: 20 }">
            <a-form-item label="日期">
                <a-date-picker v-model:value="genDaily.date" placeholder="请选择日期" />
            </a-form-item>
        </a-form>
    </a-modal>
</template>

<script setup>
import { defineComponent, ref, onMounted } from 'vue';
import { notification } from "ant-design-vue";
import request from "@/axios/request";
import TrainSelect from '@/components/TrainSelect.vue';
import { cloneDeep } from 'lodash';
import dayjs from 'dayjs';

const TRAIN_TYPE_ARRAY = window.TRAIN_TYPE_ARRAY;
const visible = ref(false);
let dailyTrain = ref({
    id: undefined,
    date: undefined,
    code: undefined,
    type: undefined,
    start: undefined,
    startPinyin: undefined,
    startTime: undefined,
    end: undefined,
    endPinyin: undefined,
    endTime: undefined,
    createTime: undefined,
    updateTime: undefined,
});
const genDailyLoading = ref(false);
const dailyTrains = ref([]);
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
        dataIndex: 'code',
        key: 'code',
    },
    {
        title: '车次类型',
        dataIndex: 'type',
        key: 'type',
    },
    {
        title: '始发站',
        dataIndex: 'start',
        key: 'start',
    },
    {
        title: '始发站拼音',
        dataIndex: 'startPinyin',
        key: 'startPinyin',
    },
    {
        title: '出发时间',
        dataIndex: 'startTime',
        key: 'startTime',
    },
    {
        title: '终点站',
        dataIndex: 'end',
        key: 'end',
    },
    {
        title: '终点站拼音',
        dataIndex: 'endPinyin',
        key: 'endPinyin',
    },
    {
        title: '到站时间',
        dataIndex: 'endTime',
        key: 'endTime',
    },
    {
        title: '操作',
        dataIndex: 'operation'
    }
];

const genDaily = ref({
      date: null
    });
const genDailyVisible = ref(false);
const params = ref({
    date: undefined,
    code: undefined,
})
const onAdd = () => {
    dailyTrain.value = {};
    visible.value = true;
};

const onEdit = (record) => {
    dailyTrain.value = JSON.parse(JSON.stringify(record));
    visible.value = true;
};

const onDelete = (record) => {
    request.delete("/business/admin/dailyTrain/delete/" + record.id).then((response) => {
        const data = response.data;
        if (data.code === 1) {
            notification.success({ description: "删除成功！" });
            handleQuery({
                page: pagination.value.current,
                pageSize: pagination.value.pageSize,
            });
        } else {
            notification.error({ description: data.message });
        }
    });
};

const handleOk = () => {
    request.post("/business/admin/dailyTrain/save", dailyTrain.value).then((response) => {
        let data = response.data;
        if (data.code === 1) {
            notification.success({ description: "保存成功！" });
            visible.value = false;
            handleQuery({
                page: pagination.value.current,
                pageSize: pagination.value.pageSize
            });
        } else {
            notification.error({ description: data.message });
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
    request.get("/business/admin/dailyTrain/page", {
        params: {
            date: params.value.date,
            trainCode: params.value.code,
            page: param.page,
            pageSize: param.pageSize
        }
    }).then((response) => {
        loading.value = false;
        let data = response.data;
        if (data.code === 1) {
            dailyTrains.value = data.data.records;
            // 设置分页控件的值
            pagination.value.current = param.page;
            pagination.value.total = data.data.total;
        } else {
            notification.error({ description: data.message });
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

const onChangeCode = (train) => {
    console.log("接收到的数据为：", train)
    let t = cloneDeep(train);
    delete t.id;
    Object.assign(dailyTrain.value, t);
};

 const onClickGenDaily = () => {
      genDailyVisible.value = true;
    };

    const handleGenDailyOk = () => {
        const date = genDaily.value.date 
        ? dayjs(genDaily.value.date).format("YYYY-MM-DD")
        : dayjs().format("YYYY-MM-DD"); // 默认当天
        genDailyLoading.value = true;
      request.get("/business/admin/dailyTrain/genDaily/" + date).then((response) => {
        let data = response.data;
        genDailyLoading.value = false;
        if (data.code === 1) {
          notification.success({description: "生成成功！"});
          genDailyVisible.value = false;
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
</script>