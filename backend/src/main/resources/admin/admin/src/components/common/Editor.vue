<template>
  <div>
    <!-- 图片上传组件辅助，仅用于触发文件选择，与旧版逻辑一致 -->
    <el-upload
      ref="upload"
      class="avatar-uploader"
      :action="getActionUrl"
      name="file"
      :headers="header"
      :show-file-list="false"
      :on-success="uploadSuccess"
      :on-error="uploadError"
      :before-upload="beforeUpload"
      style="display:none"
    ></el-upload>

    <QuillEditor
      ref="myQuillEditor"
      class="editor"
      v-model:content="htmlContent"
      contentType="html"
      :options="editorOption"
      @update:content="onContentChange"
    ></QuillEditor>
  </div>
</template>

<script>
// Vue 3 版富文本（@vueup/vue-quill），内部仍使用 Quill，行为与原版一致
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'

const toolbarOptions = [
  ['bold', 'italic', 'underline', 'strike'],
  ['blockquote', 'code-block'],
  [{ header: 1 }, { header: 2 }],
  [{ list: 'ordered' }, { list: 'bullet' }],
  [{ script: 'sub' }, { script: 'super' }],
  [{ indent: '-1' }, { indent: '+1' }],
  [{ size: ['small', false, 'large', 'huge'] }],
  [{ header: [1, 2, 3, 4, 5, 6, false] }],
  [{ color: [] }, { background: [] }],
  [{ font: [] }],
  [{ align: [] }],
  ['clean'],
  ['link', 'image', 'video']
]

export default {
  components: {
    QuillEditor
  },
  props: {
    value: {
      type: String,
      default: ''
    },
    action: {
      type: String,
      default: ''
    },
    maxSize: {
      type: Number,
      default: 4000
    }
  },
  data() {
    return {
      htmlContent: this.value || '',
      quillUpdateImg: false,
      editorOption: {
        placeholder: '',
        theme: 'snow',
        modules: {
          toolbar: {
            container: toolbarOptions,
            handlers: {
              image: function () {
                document.querySelector('.avatar-uploader input').click()
              }
            }
          }
        }
      },
      header: {
        'Token': this.$storage.get('Token')
      }
    }
  },
  computed: {
    getActionUrl() {
      return `/${this.$base.name}/` + this.action
    }
  },
  watch: {
    value(val) {
      if (val !== this.htmlContent) {
        this.htmlContent = val || ''
      }
    }
  },
  methods: {
    onContentChange(content) {
      this.$emit('input', content)
      this.$emit('update:value', content)
    },
    beforeUpload() {
      this.quillUpdateImg = true
    },
    uploadSuccess(res) {
      let quill = this.$refs.myQuillEditor.getQuill()
      if (res && res.code === 0) {
        let length = quill.getSelection() ? quill.getSelection().index : quill.getLength()
        quill.insertEmbed(length, 'image', this.$base.url + 'upload/' + res.file)
        quill.setSelection(length + 1)
      } else {
        this.$message.error(res && res.msg ? res.msg : '图片插入失败')
      }
      this.quillUpdateImg = false
    },
    uploadError() {
      this.quillUpdateImg = false
      this.$message.error('图片插入失败')
    }
  }
}
</script>

<style>
.editor {
  line-height: normal !important;
}
.ql-container {
  height: 400px;
}
</style>
