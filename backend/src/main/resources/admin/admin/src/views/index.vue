<template>
	<el-container>
		<index-header></index-header>
		<el-container>
			<index-aside></index-aside>
			<index-main></index-main>
		</el-container>
		<el-footer class="sys-footer" height="32px">
			姓名：XXX　学号：XXX　指导老师：XXX
		</el-footer>
	</el-container>
</template>
<script>
	import IndexHeader from '@/components/index/IndexHeader'
	import IndexAside from '@/components/index/IndexAsideStatic'
	import IndexMain from '@/components/index/IndexMain'
	export default {
		components: {
			IndexHeader,
			IndexAside,
			IndexMain
		}
	}
</script>

<style lang="scss" scoped>
	// 铺满全屏
	.el-container {
		position: absolute;
		width: 100%;
		top: 0;
		left: 0;
		bottom: 0;
	}
	.sys-footer {
		background-color: #142F4E;
		color: #ffffff;
		text-align: center;
		font-size: 12px;
		line-height: 32px;
		padding: 0;
	}
</style>
