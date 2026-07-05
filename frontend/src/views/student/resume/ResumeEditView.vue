<template>
  <div v-loading="loading" class="resume-editor">
    <!-- Main Content -->
    <div class="editor-layout">
      <!-- Preview Panel (Left) -->
      <div class="preview-panel">
        <div class="preview-header">
          <span class="preview-title">Preview</span>
          <el-tag size="small" effect="plain">Completeness: {{ completeness }}%</el-tag>
        </div>
        <div class="preview-scroll">
          <div class="resume-paper" :style="{ fontFamily: templateFont }">
            <!-- Name & Contact -->
            <div class="paper-header">
              <div class="avatar-section" v-if="form.photo">
                <el-avatar :size="80" :src="form.photo" />
              </div>
              <h1 class="paper-name">{{ form.name || 'Your Name' }}</h1>
              <div class="paper-contact">
                <span v-if="form.phone">{{ form.phone }}</span>
                <span v-if="form.phone && form.email" class="contact-sep">|</span>
                <span v-if="form.email">{{ form.email }}</span>
              </div>
            </div>

            <!-- Self Introduction -->
            <div v-if="form.selfIntro" class="paper-section">
              <h2 class="section-title">About Me</h2>
              <p class="section-text">{{ form.selfIntro }}</p>
            </div>

            <!-- Education -->
            <div v-if="form.education.length > 0" class="paper-section">
              <h2 class="section-title">Education</h2>
              <div v-for="(edu, idx) in form.education" :key="idx" class="paper-entry">
                <div class="entry-header">
                  <span class="entry-title">{{ edu.school }}</span>
                  <span class="entry-date">{{ edu.startDate }} - {{ edu.endDate || 'Present' }}</span>
                </div>
                <div class="entry-sub">{{ edu.major }} | {{ edu.degree }}</div>
                <div v-if="edu.gpa" class="entry-detail">GPA: {{ edu.gpa }}</div>
                <p v-if="edu.description" class="entry-desc">{{ edu.description }}</p>
              </div>
            </div>

            <!-- Experience -->
            <div v-if="form.experience.length > 0" class="paper-section">
              <h2 class="section-title">Experience</h2>
              <div v-for="(exp, idx) in form.experience" :key="idx" class="paper-entry">
                <div class="entry-header">
                  <span class="entry-title">{{ exp.company }}</span>
                  <span class="entry-date">{{ exp.startDate }} - {{ exp.endDate || 'Present' }}</span>
                </div>
                <div class="entry-sub">{{ exp.position }}</div>
                <p v-if="exp.description" class="entry-desc">{{ exp.description }}</p>
              </div>
            </div>

            <!-- Projects -->
            <div v-if="form.projects.length > 0" class="paper-section">
              <h2 class="section-title">Projects</h2>
              <div v-for="(proj, idx) in form.projects" :key="idx" class="paper-entry">
                <div class="entry-header">
                  <span class="entry-title">{{ proj.name }}</span>
                  <span class="entry-date">{{ proj.startDate }} - {{ proj.endDate || 'Present' }}</span>
                </div>
                <div class="entry-sub">Role: {{ proj.role }}</div>
                <div v-if="proj.techStack && proj.techStack.length" class="entry-tags">
                  <span v-for="tech in proj.techStack" :key="tech" class="tech-tag">{{ tech }}</span>
                </div>
                <p v-if="proj.description" class="entry-desc">{{ proj.description }}</p>
              </div>
            </div>

            <!-- Skills -->
            <div v-if="form.skills.length > 0" class="paper-section">
              <h2 class="section-title">Skills</h2>
              <div class="skills-row">
                <span v-for="skill in form.skills" :key="skill" class="skill-tag">{{ skill }}</span>
              </div>
            </div>

            <!-- Empty State -->
            <div v-if="isEmptyResume" class="paper-empty">
              <el-icon :size="40" color="#c0c4cc"><EditPen /></el-icon>
              <p>Start editing on the right to build your resume</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Editor Panel (Right) -->
      <div class="editor-panel">
        <div class="editor-sidebar">
          <div class="sidebar-section">
            <div class="completeness-card">
              <h4>Completeness</h4>
              <el-progress
                type="dashboard"
                :percentage="completeness"
                :color="completenessColors"
                :width="100"
              />
            </div>
          </div>

          <div class="sidebar-section">
            <label class="sidebar-label">Template Style</label>
            <el-select v-model="templateFont" class="template-select">
              <el-option label="Classic Serif" value="Georgia, 'Times New Roman', serif" />
              <el-option label="Modern Sans" value="'Helvetica Neue', Arial, sans-serif" />
              <el-option label="Elegant" value="'Palatino Linotype', 'Book Antiqua', Palatino, serif" />
            </el-select>
          </div>

          <div class="sidebar-actions">
            <el-button
              type="primary"
              size="large"
              class="sidebar-btn"
              :loading="saving"
              @click="handleSave"
            >
              <el-icon><Check /></el-icon>
              Save Resume
            </el-button>
            <el-button
              size="large"
              class="sidebar-btn"
              :loading="exporting"
              :disabled="!resumeId"
              @click="handleExport"
            >
              <el-icon><Download /></el-icon>
              Export PDF
            </el-button>
          </div>
        </div>

        <!-- Editable Sections -->
        <div class="editor-content">
          <el-collapse v-model="activeSections" class="sections-collapse">
            <!-- Basic Info -->
            <el-collapse-item title="Basic Information" name="basic">
              <el-form :model="form" label-position="top" size="default">
                <el-row :gutter="16">
                  <el-col :span="12">
                    <el-form-item label="Full Name">
                      <el-input v-model="form.name" placeholder="Your full name" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="Phone">
                      <el-input v-model="form.phone" placeholder="Phone number" />
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row :gutter="16">
                  <el-col :span="12">
                    <el-form-item label="Email">
                      <el-input v-model="form.email" placeholder="Email address" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="Photo">
                      <el-upload
                        :show-file-list="false"
                        :auto-upload="false"
                        :on-change="handlePhotoChange"
                        accept="image/*"
                      >
                        <el-avatar
                          :size="64"
                          :src="form.photo"
                          class="avatar-uploader"
                        >
                          <el-icon :size="24"><Plus /></el-icon>
                        </el-avatar>
                      </el-upload>
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-form-item label="Self Introduction">
                  <el-input
                    v-model="form.selfIntro"
                    type="textarea"
                    :rows="4"
                    placeholder="Briefly introduce yourself..."
                    maxlength="1000"
                    show-word-limit
                  />
                </el-form-item>
              </el-form>
            </el-collapse-item>

            <!-- Education -->
            <el-collapse-item title="Education" name="education">
              <div class="section-actions">
                <el-button type="primary" size="small" @click="openEducationDialog()">
                  <el-icon><Plus /></el-icon>
                  Add Education
                </el-button>
              </div>
              <div v-if="form.education.length === 0" class="section-empty">
                No education entries yet. Click the button above to add.
              </div>
              <div v-for="(edu, idx) in form.education" :key="idx" class="entry-card">
                <div class="entry-card-body">
                  <div class="entry-card-title">{{ edu.school }}</div>
                  <div class="entry-card-sub">{{ edu.major }} - {{ edu.degree }}</div>
                  <div class="entry-card-date">{{ edu.startDate }} ~ {{ edu.endDate || 'Present' }}</div>
                </div>
                <div class="entry-card-actions">
                  <el-button text type="primary" size="small" @click="openEducationDialog(edu, idx)">Edit</el-button>
                  <el-button text type="danger" size="small" @click="removeEducation(idx)">Delete</el-button>
                </div>
              </div>
            </el-collapse-item>

            <!-- Experience -->
            <el-collapse-item title="Experience" name="experience">
              <div class="section-actions">
                <el-button type="primary" size="small" @click="openExperienceDialog()">
                  <el-icon><Plus /></el-icon>
                  Add Experience
                </el-button>
              </div>
              <div v-if="form.experience.length === 0" class="section-empty">
                No experience entries yet. Click the button above to add.
              </div>
              <div v-for="(exp, idx) in form.experience" :key="idx" class="entry-card">
                <div class="entry-card-body">
                  <div class="entry-card-title">{{ exp.company }}</div>
                  <div class="entry-card-sub">{{ exp.position }}</div>
                  <div class="entry-card-date">{{ exp.startDate }} ~ {{ exp.endDate || 'Present' }}</div>
                </div>
                <div class="entry-card-actions">
                  <el-button text type="primary" size="small" @click="openExperienceDialog(exp, idx)">Edit</el-button>
                  <el-button text type="danger" size="small" @click="removeExperience(idx)">Delete</el-button>
                </div>
              </div>
            </el-collapse-item>

            <!-- Projects -->
            <el-collapse-item title="Projects" name="projects">
              <div class="section-actions">
                <el-button type="primary" size="small" @click="openProjectDialog()">
                  <el-icon><Plus /></el-icon>
                  Add Project
                </el-button>
              </div>
              <div v-if="form.projects.length === 0" class="section-empty">
                No project entries yet. Click the button above to add.
              </div>
              <div v-for="(proj, idx) in form.projects" :key="idx" class="entry-card">
                <div class="entry-card-body">
                  <div class="entry-card-title">{{ proj.name }}</div>
                  <div class="entry-card-sub">{{ proj.role }}</div>
                  <div class="entry-card-date">{{ proj.startDate }} ~ {{ proj.endDate || 'Present' }}</div>
                </div>
                <div class="entry-card-actions">
                  <el-button text type="primary" size="small" @click="openProjectDialog(proj, idx)">Edit</el-button>
                  <el-button text type="danger" size="small" @click="removeProject(idx)">Delete</el-button>
                </div>
              </div>
            </el-collapse-item>

            <!-- Skills -->
            <el-collapse-item title="Skills" name="skills">
              <div class="skills-input-area">
                <el-input
                  v-model="newSkill"
                  placeholder="Type a skill and press Enter"
                  @keyup.enter="addSkill"
                >
                  <template #append>
                    <el-button @click="addSkill">Add</el-button>
                  </template>
                </el-input>
              </div>
              <div v-if="form.skills.length === 0" class="section-empty">
                No skills added yet. Type a skill above and press Enter.
              </div>
              <div v-else class="skills-tags">
                <el-tag
                  v-for="(skill, idx) in form.skills"
                  :key="idx"
                  closable
                  :disable-transitions
                  @close="removeSkill(idx)"
                  class="skill-tag-item"
                >
                  {{ skill }}
                </el-tag>
              </div>
            </el-collapse-item>
          </el-collapse>
        </div>
      </div>
    </div>

    <!-- Education Dialog -->
    <el-dialog
      v-model="educationDialog.visible"
      :title="educationDialog.isEdit ? 'Edit Education' : 'Add Education'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="educationDialog.form" label-position="top">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="School" required>
              <el-input v-model="educationDialog.form.school" placeholder="School name" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Major" required>
              <el-input v-model="educationDialog.form.major" placeholder="Major" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="Degree" required>
              <el-select v-model="educationDialog.form.degree" placeholder="Select degree" style="width: 100%">
                <el-option label="High School" value="High School" />
                <el-option label="Associate" value="Associate" />
                <el-option label="Bachelor" value="Bachelor" />
                <el-option label="Master" value="Master" />
                <el-option label="PhD" value="PhD" />
                <el-option label="Other" value="Other" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="Start Date" required>
              <el-date-picker
                v-model="educationDialog.form.startDate"
                type="month"
                placeholder="Start"
                value-format="YYYY-MM"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="End Date">
              <el-date-picker
                v-model="educationDialog.form.endDate"
                type="month"
                placeholder="End (or blank)"
                value-format="YYYY-MM"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="GPA">
              <el-input v-model="educationDialog.form.gpa" placeholder="e.g. 3.8/4.0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="Description">
          <el-input
            v-model="educationDialog.form.description"
            type="textarea"
            :rows="3"
            placeholder="Relevant coursework, achievements, etc."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="educationDialog.visible = false">Cancel</el-button>
        <el-button type="primary" @click="confirmEducation">Confirm</el-button>
      </template>
    </el-dialog>

    <!-- Experience Dialog -->
    <el-dialog
      v-model="experienceDialog.visible"
      :title="experienceDialog.isEdit ? 'Edit Experience' : 'Add Experience'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="experienceDialog.form" label-position="top">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="Company" required>
              <el-input v-model="experienceDialog.form.company" placeholder="Company name" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Position" required>
              <el-input v-model="experienceDialog.form.position" placeholder="Job title" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="Start Date" required>
              <el-date-picker
                v-model="experienceDialog.form.startDate"
                type="month"
                placeholder="Start"
                value-format="YYYY-MM"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="End Date">
              <el-date-picker
                v-model="experienceDialog.form.endDate"
                type="month"
                placeholder="End (leave blank if current)"
                value-format="YYYY-MM"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="Description">
          <el-input
            v-model="experienceDialog.form.description"
            type="textarea"
            :rows="4"
            placeholder="Describe your responsibilities and achievements..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="experienceDialog.visible = false">Cancel</el-button>
        <el-button type="primary" @click="confirmExperience">Confirm</el-button>
      </template>
    </el-dialog>

    <!-- Project Dialog -->
    <el-dialog
      v-model="projectDialog.visible"
      :title="projectDialog.isEdit ? 'Edit Project' : 'Add Project'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="projectDialog.form" label-position="top">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="Project Name" required>
              <el-input v-model="projectDialog.form.name" placeholder="Project name" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Role" required>
              <el-input v-model="projectDialog.form.role" placeholder="Your role" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="Start Date" required>
              <el-date-picker
                v-model="projectDialog.form.startDate"
                type="month"
                placeholder="Start"
                value-format="YYYY-MM"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="End Date">
              <el-date-picker
                v-model="projectDialog.form.endDate"
                type="month"
                placeholder="End (leave blank if ongoing)"
                value-format="YYYY-MM"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="Tech Stack">
          <div class="tech-input-wrapper">
            <el-input
              v-model="projectDialog.newTech"
              placeholder="Type tech and press Enter"
              @keyup.enter="addProjectTech"
            >
              <template #append>
                <el-button @click="addProjectTech">Add</el-button>
              </template>
            </el-input>
            <div v-if="projectDialog.form.techStack.length" class="tech-tags-row">
              <el-tag
                v-for="(tech, tIdx) in projectDialog.form.techStack"
                :key="tIdx"
                closable
                size="small"
                @close="removeProjectTech(tIdx)"
              >
                {{ tech }}
              </el-tag>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="Description">
          <el-input
            v-model="projectDialog.form.description"
            type="textarea"
            :rows="4"
            placeholder="Describe the project, your contributions, and outcomes..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="projectDialog.visible = false">Cancel</el-button>
        <el-button type="primary" @click="confirmProject">Confirm</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

import {
  getResume as getResumeDetail,
  createResume,
  updateResume,
  exportPdf as apiExportResumePdf
} from '@/api/resume'

// ---- TypeScript Interfaces ----
interface Education {
  school: string
  major: string
  degree: string
  startDate: string
  endDate: string
  gpa: string
  description: string
}

interface Experience {
  company: string
  position: string
  startDate: string
  endDate: string
  description: string
}

interface Project {
  name: string
  role: string
  startDate: string
  endDate: string
  techStack: string[]
  description: string
}

interface ResumeForm {
  id?: number
  title: string
  name: string
  phone: string
  email: string
  photo: string
  selfIntro: string
  education: Education[]
  experience: Experience[]
  projects: Project[]
  skills: string[]
}

// ---- Dialog State Interfaces ----
interface EducationDialogState {
  visible: boolean
  isEdit: boolean
  editIndex: number
  form: Education
}

interface ExperienceDialogState {
  visible: boolean
  isEdit: boolean
  editIndex: number
  form: Experience
}

interface ProjectDialogState {
  visible: boolean
  isEdit: boolean
  editIndex: number
  form: Project
  newTech: string
}

// ---- Route & Router ----
const route = useRoute()
const router = useRouter()
const resumeId = computed(() => {
  const id = route.params.id
  return id ? Number(id) : null
})
const isEditMode = computed(() => !!resumeId.value)

// ---- Loading / Saving State ----
const loading = ref(false)
const saving = ref(false)
const exporting = ref(false)

// ---- Form Data ----
const form = reactive<ResumeForm>({
  title: '',
  name: '',
  phone: '',
  email: '',
  photo: '',
  selfIntro: '',
  education: [],
  experience: [],
  projects: [],
  skills: []
})

// ---- Collapse Active Sections ----
const activeSections = ref(['basic', 'education', 'experience', 'projects', 'skills'])

// ---- Template Font ----
const templateFont = ref("'Helvetica Neue', Arial, sans-serif")

// ---- New Skill Input ----
const newSkill = ref('')

// ---- Completeness ----
const completeness = computed(() => {
  let score = 0
  const total = 6

  if (form.name) score++
  if (form.phone || form.email) score++
  if (form.selfIntro) score++
  if (form.education.length > 0) score++
  if (form.experience.length > 0) score++
  if (form.skills.length > 0) score++

  return Math.round((score / total) * 100)
})

const completenessColors = computed(() => {
  if (completeness.value < 40) return '#f56c6c'
  if (completeness.value < 70) return '#e6a23c'
  return '#67c23a'
})

const isEmptyResume = computed(() => {
  return !form.name && !form.phone && !form.email && !form.selfIntro &&
    form.education.length === 0 && form.experience.length === 0 &&
    form.projects.length === 0 && form.skills.length === 0
})

// ---- Skills ----
function addSkill() {
  const s = newSkill.value.trim()
  if (!s) return
  if (form.skills.includes(s)) {
    ElMessage.warning('Skill already exists')
    return
  }
  form.skills.push(s)
  newSkill.value = ''
}

function removeSkill(idx: number) {
  form.skills.splice(idx, 1)
}

// ---- Photo ----
function handlePhotoChange(file: any) {
  const reader = new FileReader()
  reader.onload = (e: any) => {
    form.photo = e.target.result
  }
  reader.readAsDataURL(file.raw || file)
}

// ---- Education Dialog ----
const educationDialog = reactive<EducationDialogState>({
  visible: false,
  isEdit: false,
  editIndex: -1,
  form: {
    school: '',
    major: '',
    degree: '',
    startDate: '',
    endDate: '',
    gpa: '',
    description: ''
  }
})

function openEducationDialog(edu?: Education, idx?: number) {
  if (edu && idx !== undefined) {
    educationDialog.isEdit = true
    educationDialog.editIndex = idx
    educationDialog.form = { ...edu }
  } else {
    educationDialog.isEdit = false
    educationDialog.editIndex = -1
    educationDialog.form = {
      school: '',
      major: '',
      degree: '',
      startDate: '',
      endDate: '',
      gpa: '',
      description: ''
    }
  }
  educationDialog.visible = true
}

function confirmEducation() {
  const f = educationDialog.form
  if (!f.school || !f.major || !f.degree || !f.startDate) {
    ElMessage.warning('Please fill in all required fields')
    return
  }
  if (educationDialog.isEdit) {
    form.education[educationDialog.editIndex] = { ...f }
  } else {
    form.education.push({ ...f })
  }
  educationDialog.visible = false
}

function removeEducation(idx: number) {
  form.education.splice(idx, 1)
}

// ---- Experience Dialog ----
const experienceDialog = reactive<ExperienceDialogState>({
  visible: false,
  isEdit: false,
  editIndex: -1,
  form: {
    company: '',
    position: '',
    startDate: '',
    endDate: '',
    description: ''
  }
})

function openExperienceDialog(exp?: Experience, idx?: number) {
  if (exp && idx !== undefined) {
    experienceDialog.isEdit = true
    experienceDialog.editIndex = idx
    experienceDialog.form = { ...exp }
  } else {
    experienceDialog.isEdit = false
    experienceDialog.editIndex = -1
    experienceDialog.form = {
      company: '',
      position: '',
      startDate: '',
      endDate: '',
      description: ''
    }
  }
  experienceDialog.visible = true
}

function confirmExperience() {
  const f = experienceDialog.form
  if (!f.company || !f.position || !f.startDate) {
    ElMessage.warning('Please fill in all required fields')
    return
  }
  if (experienceDialog.isEdit) {
    form.experience[experienceDialog.editIndex] = { ...f }
  } else {
    form.experience.push({ ...f })
  }
  experienceDialog.visible = false
}

function removeExperience(idx: number) {
  form.experience.splice(idx, 1)
}

// ---- Project Dialog ----
const projectDialog = reactive<ProjectDialogState>({
  visible: false,
  isEdit: false,
  editIndex: -1,
  form: {
    name: '',
    role: '',
    startDate: '',
    endDate: '',
    techStack: [],
    description: ''
  },
  newTech: ''
})

function openProjectDialog(proj?: Project, idx?: number) {
  if (proj && idx !== undefined) {
    projectDialog.isEdit = true
    projectDialog.editIndex = idx
    projectDialog.form = { ...proj, techStack: [...(proj.techStack || [])] }
  } else {
    projectDialog.isEdit = false
    projectDialog.editIndex = -1
    projectDialog.form = {
      name: '',
      role: '',
      startDate: '',
      endDate: '',
      techStack: [],
      description: ''
    }
  }
  projectDialog.newTech = ''
  projectDialog.visible = true
}

function addProjectTech() {
  const t = projectDialog.newTech.trim()
  if (!t) return
  if (projectDialog.form.techStack.includes(t)) return
  projectDialog.form.techStack.push(t)
  projectDialog.newTech = ''
}

function removeProjectTech(idx: number) {
  projectDialog.form.techStack.splice(idx, 1)
}

function confirmProject() {
  const f = projectDialog.form
  if (!f.name || !f.role || !f.startDate) {
    ElMessage.warning('Please fill in all required fields')
    return
  }
  if (projectDialog.isEdit) {
    form.projects[projectDialog.editIndex] = { ...f, techStack: [...f.techStack] }
  } else {
    form.projects.push({ ...f, techStack: [...f.techStack] })
  }
  projectDialog.visible = false
}

function removeProject(idx: number) {
  form.projects.splice(idx, 1)
}

// ---- Save & Export ----
async function handleSave() {
  saving.value = true
  try {
    const payload = {
      ...form,
      education: form.education.map(e => ({ ...e })),
      experience: form.experience.map(e => ({ ...e })),
      projects: form.projects.map(p => ({ ...p, techStack: [...p.techStack] })),
      skills: [...form.skills]
    }
    if (resumeId.value) {
      await updateResume(resumeId.value, payload)
    } else {
      await createResume(payload)
    }
    ElMessage.success('Resume saved successfully')
  } catch (error) {
    console.error('Failed to save resume:', error)
    ElMessage.error('Failed to save resume')
  } finally {
    saving.value = false
  }
}

async function handleExport() {
  if (!resumeId.value) {
    ElMessage.warning('Please save the resume first before exporting')
    return
  }
  exporting.value = true
  try {
    const res = await apiExportResumePdf(resumeId.value)
    const blob = res.data || res
    const url = window.URL.createObjectURL(new Blob([blob]))
    const link = document.createElement('a')
    link.href = url
    link.download = `${form.title || 'resume'}.pdf`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('Resume exported successfully')
  } catch (error) {
    console.error('Failed to export resume:', error)
    ElMessage.error('Failed to export resume')
  } finally {
    exporting.value = false
  }
}

// ---- Load Resume Detail ----
async function fetchResumeDetail() {
  if (!resumeId.value) return
  loading.value = true
  try {
    const res = await getResumeDetail(resumeId.value)
    const data = res.data || res
    Object.assign(form, {
      id: data.id,
      title: data.title || '',
      name: data.name || '',
      phone: data.phone || '',
      email: data.email || '',
      photo: data.photo || '',
      selfIntro: data.selfIntro || '',
      education: data.education || [],
      experience: data.experience || [],
      projects: data.projects || [],
      skills: data.skills || []
    })
  } catch (error) {
    console.error('Failed to load resume:', error)
    ElMessage.error('Failed to load resume details')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (isEditMode.value) {
    fetchResumeDetail()
  }
})
</script>

<style scoped lang="scss">
.resume-editor {
  height: calc(100vh - 116px);
  overflow: hidden;

  .editor-layout {
    display: flex;
    height: 100%;
    gap: 20px;
  }

  // ========== Preview Panel ==========
  .preview-panel {
    width: 40%;
    min-width: 380px;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
    display: flex;
    flex-direction: column;
    overflow: hidden;

    .preview-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 12px 20px;
      border-bottom: 1px solid #ebeef5;
      background: #fafafa;

      .preview-title {
        font-size: 14px;
        font-weight: 600;
        color: #303133;
      }
    }

    .preview-scroll {
      flex: 1;
      overflow-y: auto;
      padding: 24px;
      background: #f0f2f5;
    }

    .resume-paper {
      background: #fff;
      padding: 40px 32px;
      min-height: 100%;
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
      border-radius: 4px;
    }

    .paper-header {
      text-align: center;
      margin-bottom: 24px;
      padding-bottom: 20px;
      border-bottom: 2px solid #303133;

      .avatar-section {
        margin-bottom: 12px;
      }

      .paper-name {
        font-size: 26px;
        font-weight: 700;
        color: #303133;
        margin: 0 0 8px;
        letter-spacing: 2px;
      }

      .paper-contact {
        font-size: 13px;
        color: #606266;

        .contact-sep {
          margin: 0 10px;
          color: #c0c4cc;
        }
      }
    }

    .paper-section {
      margin-bottom: 20px;
    }

    .section-title {
      font-size: 15px;
      font-weight: 600;
      color: #303133;
      margin: 0 0 10px;
      padding-bottom: 6px;
      border-bottom: 1px solid #e4e7ed;
      text-transform: uppercase;
      letter-spacing: 1px;
    }

    .section-text {
      font-size: 13px;
      line-height: 1.8;
      color: #606266;
      margin: 0;
    }

    .paper-entry {
      margin-bottom: 14px;

      &:last-child {
        margin-bottom: 0;
      }
    }

    .entry-header {
      display: flex;
      justify-content: space-between;
      align-items: baseline;
      margin-bottom: 4px;

      .entry-title {
        font-size: 14px;
        font-weight: 600;
        color: #303133;
      }

      .entry-date {
        font-size: 12px;
        color: #909399;
        white-space: nowrap;
      }
    }

    .entry-sub {
      font-size: 13px;
      color: #606266;
      margin-bottom: 4px;
    }

    .entry-detail {
      font-size: 12px;
      color: #909399;
      margin-bottom: 4px;
    }

    .entry-desc {
      font-size: 12px;
      line-height: 1.6;
      color: #606266;
      margin: 4px 0 0;
      white-space: pre-wrap;
    }

    .entry-tags {
      display: flex;
      flex-wrap: wrap;
      gap: 4px;
      margin: 4px 0;

      .tech-tag {
        font-size: 11px;
        background: #ecf5ff;
        color: #409eff;
        padding: 1px 8px;
        border-radius: 3px;
      }
    }

    .skills-row {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;

      .skill-tag {
        font-size: 12px;
        background: #f0f9eb;
        color: #67c23a;
        padding: 4px 12px;
        border-radius: 14px;
        border: 1px solid #e1f3d8;
      }
    }

    .paper-empty {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 60px 20px;
      color: #c0c4cc;

      p {
        margin-top: 12px;
        font-size: 14px;
      }
    }
  }

  // ========== Editor Panel ==========
  .editor-panel {
    flex: 1;
    display: flex;
    gap: 16px;
    min-width: 0;
    overflow: hidden;
  }

  .editor-sidebar {
    width: 200px;
    flex-shrink: 0;

    .sidebar-section {
      margin-bottom: 20px;
    }

    .completeness-card {
      background: #fff;
      border-radius: 8px;
      padding: 20px;
      text-align: center;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);

      h4 {
        margin: 0 0 12px;
        font-size: 14px;
        color: #303133;
      }
    }

    .sidebar-label {
      display: block;
      font-size: 13px;
      color: #606266;
      margin-bottom: 6px;
    }

    .template-select {
      width: 100%;
    }

    .sidebar-actions {
      .sidebar-btn {
        width: 100%;
        margin-bottom: 10px;

        &:last-child {
          margin-bottom: 0;
        }
      }
    }
  }

  .editor-content {
    flex: 1;
    overflow-y: auto;
    min-width: 0;
  }

  .sections-collapse {
    background: transparent;
    border: none;

    :deep(.el-collapse-item__header) {
      background: #fff;
      padding: 0 16px;
      font-weight: 600;
      font-size: 15px;
      border-radius: 6px;
      margin-bottom: 8px;
      box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
    }

    :deep(.el-collapse-item__wrap) {
      background: #fff;
      border-radius: 0 0 6px 6px;
      margin-bottom: 8px;
      box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
    }

    :deep(.el-collapse-item__content) {
      padding: 16px;
    }
  }

  .section-actions {
    margin-bottom: 12px;
  }

  .section-empty {
    text-align: center;
    padding: 24px;
    color: #c0c4cc;
    font-size: 13px;
  }

  .entry-card {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 16px;
    background: #f8f9fa;
    border-radius: 6px;
    margin-bottom: 8px;
    border: 1px solid #ebeef5;
    transition: border-color 0.2s;

    &:hover {
      border-color: #409eff;
    }

    .entry-card-body {
      flex: 1;
      min-width: 0;
    }

    .entry-card-title {
      font-size: 14px;
      font-weight: 600;
      color: #303133;
    }

    .entry-card-sub {
      font-size: 13px;
      color: #606266;
      margin-top: 2px;
    }

    .entry-card-date {
      font-size: 12px;
      color: #909399;
      margin-top: 2px;
    }

    .entry-card-actions {
      display: flex;
      gap: 4px;
      flex-shrink: 0;
      margin-left: 12px;
    }
  }

  .skills-input-area {
    margin-bottom: 12px;
  }

  .skills-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;

    .skill-tag-item {
      font-size: 13px;
    }
  }

  .tech-input-wrapper {
    .tech-tags-row {
      display: flex;
      flex-wrap: wrap;
      gap: 6px;
      margin-top: 8px;
    }
  }

  .avatar-uploader {
    cursor: pointer;
    border: 2px dashed #d9d9d9;
    border-radius: 50%;
    transition: border-color 0.2s;

    &:hover {
      border-color: #409eff;
    }
  }
}
</style>
