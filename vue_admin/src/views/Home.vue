<template>
  <a-layout id="components-layout-demo-top-side-2">
    <Header />
    <a-layout>
      <Sider />
      <a-layout-content :style="{ background: '#fff', padding: '24px', margin: 0, minHeight: '900px' }">
        <RouterView></RouterView>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>
<script setup>
import { ref } from 'vue';
import Header from '@/components/Header.vue';
import Sider from '@/components/Sider.vue';
</script>
<style>

</style>  