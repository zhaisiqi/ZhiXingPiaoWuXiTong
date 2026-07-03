<template>
    <div>
        <a-select v-model:value="stationName" allowClear :filterOption="filterTrainCodeOption" 
            placeholder="请选择车站" @change="onChange" :style="{width: localWidth}">
            <a-select-option v-for="item in stations" :key="item.name" :value="item.name"
                :label="item.name + item.namePinyin + item.namePy">
               {{item.name}} {{item.namePinyin}} ~ {{item.namePy}}
            </a-select-option>
        </a-select>
    </div>
</template>
<script lang="js" setup>
import { onMounted, ref,defineProps,defineEmits,watch} from 'vue'    
import request from '@/axios/request'
import { notification } from 'ant-design-vue';
import { isEmpty } from 'lodash';
const props = defineProps({
    modelValue: null,
    width:null,
});
const localWidth = ref(props.width);
const emit = defineEmits(['update:modelValue'],['change']);

const stationName = ref();
const stations = ref([]);

watch(() => props.modelValue, () => { 
    stationName.value = props.modelValue;
},{immediate: true});


const onChange = (value) => { 
    emit('update:modelValue', value);
    //
}

onMounted(() => { 
    queryStation();
})

const queryStation = () => { 
     request.get("/business/admin/station/query-all").then((response) => {
        let data = response.data;
        if (data.code === 1) {
            stations.value = data.data;
            console.log("所有车站信息",stations.value);
        } else {
            notification.error({description: data.message});
        }
    });
}

const filterTrainCodeOption = (input, option) => {
    //返回值 true 表示匹配成功，返回 false 表示匹配失败
    return option.label.toLowerCase().indexOf(input.toLowerCase()) >= 0;
};
</script>
<style scoped>

</style>