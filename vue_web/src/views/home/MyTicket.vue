<template>
    <p>
        <a-space>
            <a-button type="primary" @click="handleQuery()">刷新</a-button>
        </a-space>
    </p>
    <a-table :dataSource="tickets"
             :columns="columns"
             :pagination="pagination"
             @change="handleTableChange"
             :loading="loading">
        <template #bodyCell="{ column, record }">
            <template v-if="column.dataIndex === 'passengerType'">
                <span>{{ formatePassengerType(record.passengerType) }}</span>
            </template>
                    <template v-else-if="column.dataIndex === 'seatCol'">
                        <span v-for="item in SEAT_COL_ARRAY" :key="item.code">
                          <span v-if="item.code === record.seatCol && item.type === record.seatType">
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
import request from "@/axios/request"

const SEAT_COL_ARRAY = window.SEAT_COL_ARRAY;
const SEAT_TYPE_ARRAY = window.SEAT_TYPE_ARRAY;
const visible = ref(false);
let ticket = ref({
    id: undefined,
    memberId: undefined,
    passengerId: undefined,
    passengerName: undefined,
    trainDate: undefined,
    trainCode: undefined,
    carriageIndex: undefined,
    seatRow: undefined,
    seatCol: undefined,
    startStation: undefined,
    startTime: undefined,
    endStation: undefined,
    endTime: undefined,
    seatType: undefined,
    createTime: undefined,
    updateTime: undefined,
});
const tickets = ref([]);
// 分页的三个属性名是固定的
const pagination = ref({
    total: 0,
    current: 1,
    pageSize: 10,
});
let loading = ref(false);
const columns = [
    {
        title: '姓名',
        dataIndex: 'passengerName',
        key: 'passengerName',
    },
    {
        title: '日期',
        dataIndex: 'trainDate',
        key: 'trainDate',
    },
    {
        title: '车次编号',
        dataIndex: 'trainCode',
        key: 'trainCode',
    },
    {
        title: '出发站',
        dataIndex: 'startStation',
        key: 'startStation',
    },
    {
        title: '出发时间',
        dataIndex: 'startTime',
        key: 'startTime',
    },
    {
        title: '到达站',
        dataIndex: 'endStation',
        key: 'endStation',
    },
    {
        title: '到站时间',
        dataIndex: 'endTime',
        key: 'endTime',
    },
     {
        title: '历经时间',
        key: 'duration',
        customRender: ({ record }) => {
            if (!record.startTime || !record.endTime) return '-';

            // 解析 "HH:mm:ss" 格式
            const parseTime = (timeStr) => {
                const [hours, minutes, seconds] = timeStr.split(':').map(Number);
                return hours * 60 + minutes; // 转换为分钟数
            };

            const startMinutes = parseTime(record.startTime);
            const endMinutes = parseTime(record.endTime);
            const diffMinutes = endMinutes - startMinutes;

            // 处理跨天情况（如果endTime小于startTime，说明跨天）
            const totalDiffMinutes = diffMinutes >= 0 ? diffMinutes : (24 * 60 + diffMinutes);

            const hours = Math.floor(totalDiffMinutes / 60);
            const minutes = totalDiffMinutes % 60;

            if (hours > 0) {
                return `${hours}小时${minutes}分钟`;
            }
            return `${minutes}分钟`;
        }
    },
    {
        title: '用户类型',
        dataIndex: 'passengerType',
        key: 'passengerType',
    },
    {
        title: '座位类型',
        dataIndex: 'seatType',
        key: 'seatType',
    },
    {
        title: '座位信息',
        dataIndex: 'seatInfo',
        key: 'seatInfo',
    }
];
//格式化乘客类型
const formatePassengerType = (passengerType) =>{
    const passengerTypeMap = {
        "1":'成人票',
        "2":'儿童票',
        "3":'学生票'
    }
    return passengerTypeMap[passengerType] || '-';
}
const handleQuery = (param) => {
    if (!param) {
        param = {
            page: 1,
            pageSize: pagination.value.pageSize
        };
    }
    loading.value = true;
    request.get("/member/ticket/page", {
        params: {
            page: param.page,
            pageSize: param.pageSize
        }
    }).then((response) => {
        loading.value = false;
        let data = response.data;
        if (data.code === 1) {
            tickets.value = data.data.records;
            // 设置分页控件的值
            pagination.value.current = param.page;
            pagination.value.total = data.data.total;
        } else {
            tickets.value = [];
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