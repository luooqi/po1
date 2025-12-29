/**
 * 语音合成模块 - 基于Web Speech API
 * 实现选中文本的语音合成功能
 */
class TextToSpeech {
    constructor() {
        this.synth = window.speechSynthesis;
        this.voices = [];
        this.currentUtterance = null;
        this.isPlaying = false;
        this.settings = {
            rate: 1.0,      // 语速 (0.1 - 10)
            pitch: 1.0,     // 音调 (0 - 2)
            volume: 1.0,    // 音量 (0 - 1)
            lang: 'zh-CN'   // 语言
        };
        
        this.init();
    }
    
    /**
     * 初始化语音合成
     */
    init() {
        // 检查浏览器支持
        if (!this.synth) {
            console.warn('当前浏览器不支持语音合成功能');
            return;
        }
        
        // 加载可用语音
        this.loadVoices();
        
        // 监听语音列表变化
        if (speechSynthesis.onvoiceschanged !== undefined) {
            speechSynthesis.onvoiceschanged = () => {
                this.loadVoices();
            };
        }
        
        // 绑定文本选择事件
        this.bindTextSelectionEvents();
        
        // 创建控制UI
        this.createControlUI();
        
        console.log('语音合成模块初始化完成');
    }
    
    /**
     * 加载可用语音
     */
    loadVoices() {
        this.voices = this.synth.getVoices();
        console.log('可用语音数量:', this.voices.length);
        
        // 优先选择中文语音
        const chineseVoice = this.voices.find(voice => 
            voice.lang.includes('zh') || voice.lang.includes('CN')
        );
        
        if (chineseVoice) {
            this.settings.voice = chineseVoice;
            console.log('选择中文语音:', chineseVoice.name);
        }
    }
    
    /**
     * 绑定文本选择事件
     */
    bindTextSelectionEvents() {
        let selectionTimeout;
        
        document.addEventListener('mouseup', () => {
            clearTimeout(selectionTimeout);
            selectionTimeout = setTimeout(() => {
                this.handleTextSelection();
            }, 100);
        });
        
        document.addEventListener('keyup', (e) => {
            // 监听键盘选择文本
            if (e.shiftKey || e.key === 'ArrowLeft' || e.key === 'ArrowRight') {
                clearTimeout(selectionTimeout);
                selectionTimeout = setTimeout(() => {
                    this.handleTextSelection();
                }, 100);
            }
        });
    }
    
    /**
     * 处理文本选择
     */
    handleTextSelection() {
        const selectedText = window.getSelection().toString().trim();
        
        if (selectedText && selectedText.length > 0) {
            this.showSpeechButton(selectedText);
        } else {
            this.hideSpeechButton();
        }
    }
    
    /**
     * 显示语音按钮
     */
    showSpeechButton(text) {
        let speechBtn = document.getElementById('speech-btn');
        
        if (!speechBtn) {
            speechBtn = document.createElement('button');
            speechBtn.id = 'speech-btn';
            speechBtn.className = 'btn btn-primary btn-sm speech-btn';
            speechBtn.innerHTML = '<i class="fas fa-volume-up"></i> 朗读';
            document.body.appendChild(speechBtn);
        }
        
        // 获取选择区域的位置
        const selection = window.getSelection();
        if (selection.rangeCount > 0) {
            const range = selection.getRangeAt(0);
            const rect = range.getBoundingClientRect();
            
            speechBtn.style.position = 'fixed';
            speechBtn.style.left = `${rect.left + window.scrollX}px`;
            speechBtn.style.top = `${rect.bottom + window.scrollY + 5}px`;
            speechBtn.style.zIndex = '9999';
            speechBtn.style.display = 'block';
            
            // 绑定点击事件
            speechBtn.onclick = () => {
                this.speak(text);
                this.hideSpeechButton();
            };
        }
    }
    
    /**
     * 隐藏语音按钮
     */
    hideSpeechButton() {
        const speechBtn = document.getElementById('speech-btn');
        if (speechBtn) {
            speechBtn.style.display = 'none';
        }
    }
    
    /**
     * 语音合成
     */
    speak(text) {
        if (!this.synth) {
            alert('当前浏览器不支持语音合成功能');
            return;
        }
        
        // 停止当前播放
        this.stop();
        
        if (text.trim() === '') {
            return;
        }
        
        // 创建语音实例
        this.currentUtterance = new SpeechSynthesisUtterance(text);
        
        // 设置语音参数
        this.currentUtterance.rate = this.settings.rate;
        this.currentUtterance.pitch = this.settings.pitch;
        this.currentUtterance.volume = this.settings.volume;
        this.currentUtterance.lang = this.settings.lang;
        
        if (this.settings.voice) {
            this.currentUtterance.voice = this.settings.voice;
        }
        
        // 设置事件监听
        this.currentUtterance.onstart = () => {
            this.isPlaying = true;
            this.updateControlUI();
            console.log('开始语音合成:', text.substring(0, 50) + '...');
        };
        
        this.currentUtterance.onend = () => {
            this.isPlaying = false;
            this.currentUtterance = null;
            this.updateControlUI();
            console.log('语音合成结束');
        };
        
        this.currentUtterance.onerror = (event) => {
            console.error('语音合成错误:', event.error);
            this.isPlaying = false;
            this.currentUtterance = null;
            this.updateControlUI();
        };
        
        // 开始语音合成
        this.synth.speak(this.currentUtterance);
    }
    
    /**
     * 停止语音合成
     */
    stop() {
        if (this.synth.speaking) {
            this.synth.cancel();
        }
        this.isPlaying = false;
        this.currentUtterance = null;
        this.updateControlUI();
    }
    
    /**
     * 暂停语音合成
     */
    pause() {
        if (this.synth.speaking && !this.synth.paused) {
            this.synth.pause();
        }
    }
    
    /**
     * 恢复语音合成
     */
    resume() {
        if (this.synth.paused) {
            this.synth.resume();
        }
    }
    
    /**
     * 创建控制UI
     */
    createControlUI() {
        // 创建浮动控制面板
        const controlPanel = document.createElement('div');
        controlPanel.id = 'speech-control-panel';
        controlPanel.className = 'speech-control-panel';
        controlPanel.innerHTML = `
            <div class="speech-control-header">
                <span><i class="fas fa-volume-up"></i> 语音控制</span>
                <button class="btn btn-sm btn-outline-secondary" id="toggle-speech-panel">
                    <i class="fas fa-chevron-up"></i>
                </button>
            </div>
            <div class="speech-control-body" id="speech-control-body">
                <div class="row mb-2">
                    <div class="col-6">
                        <label class="form-label">语速</label>
                        <input type="range" class="form-range" id="speech-rate" 
                               min="0.1" max="2" step="0.1" value="1">
                        <small class="text-muted" id="rate-value">1.0</small>
                    </div>
                    <div class="col-6">
                        <label class="form-label">音调</label>
                        <input type="range" class="form-range" id="speech-pitch" 
                               min="0" max="2" step="0.1" value="1">
                        <small class="text-muted" id="pitch-value">1.0</small>
                    </div>
                </div>
                <div class="row mb-2">
                    <div class="col-6">
                        <label class="form-label">音量</label>
                        <input type="range" class="form-range" id="speech-volume" 
                               min="0" max="1" step="0.1" value="1">
                        <small class="text-muted" id="volume-value">1.0</small>
                    </div>
                    <div class="col-6">
                        <label class="form-label">语言</label>
                        <select class="form-select form-select-sm" id="speech-lang">
                            <option value="zh-CN">中文</option>
                        </select>
                    </div>
                </div>
                <div class="speech-control-buttons">
                    <button class="btn btn-sm btn-success" id="speech-play-btn" disabled>
                        <i class="fas fa-play"></i> 播放
                    </button>
                    <button class="btn btn-sm btn-warning" id="speech-pause-btn" disabled>
                        <i class="fas fa-pause"></i> 暂停
                    </button>
                    <button class="btn btn-sm btn-danger" id="speech-stop-btn" disabled>
                        <i class="fas fa-stop"></i> 停止
                    </button>
                </div>
                <div class="mt-2">
                    <small class="text-muted">
                        <i class="fas fa-info-circle"></i> 
                        选中文本后点击朗读按钮或使用快捷键 Ctrl+Shift+S
                    </small>
                </div>
            </div>
        `;
        
        document.body.appendChild(controlPanel);
        
        // 绑定控制事件
        this.bindControlEvents();
    }
    
    /**
     * 绑定控制事件
     */
    bindControlEvents() {
        // 折叠/展开面板
        document.getElementById('toggle-speech-panel').addEventListener('click', () => {
            const body = document.getElementById('speech-control-body');
            const icon = document.querySelector('#toggle-speech-panel i');
            
            if (body.style.display === 'none') {
                body.style.display = 'block';
                icon.className = 'fas fa-chevron-up';
            } else {
                body.style.display = 'none';
                icon.className = 'fas fa-chevron-down';
            }
        });
        
        // 语速控制
        document.getElementById('speech-rate').addEventListener('input', (e) => {
            this.settings.rate = parseFloat(e.target.value);
            document.getElementById('rate-value').textContent = e.target.value;
        });
        
        // 音调控制
        document.getElementById('speech-pitch').addEventListener('input', (e) => {
            this.settings.pitch = parseFloat(e.target.value);
            document.getElementById('pitch-value').textContent = e.target.value;
        });
        
        // 音量控制
        document.getElementById('speech-volume').addEventListener('input', (e) => {
            this.settings.volume = parseFloat(e.target.value);
            document.getElementById('volume-value').textContent = e.target.value;
        });
        
        // 语言选择
        document.getElementById('speech-lang').addEventListener('change', (e) => {
            this.settings.lang = e.target.value;
            this.loadVoices(); // 重新加载对应语言的语音
        });
        
        // 播放按钮
        document.getElementById('speech-play-btn').addEventListener('click', () => {
            const selectedText = window.getSelection().toString().trim();
            if (selectedText) {
                this.speak(selectedText);
            } else {
                alert('请先选择要朗读的文本');
            }
        });
        
        // 暂停按钮
        document.getElementById('speech-pause-btn').addEventListener('click', () => {
            this.pause();
        });
        
        // 停止按钮
        document.getElementById('speech-stop-btn').addEventListener('click', () => {
            this.stop();
        });
        
        // 快捷键支持
        document.addEventListener('keydown', (e) => {
            if (e.ctrlKey && e.shiftKey && e.key === 'S') {
                e.preventDefault();
                const selectedText = window.getSelection().toString().trim();
                if (selectedText) {
                    this.speak(selectedText);
                }
            }
        });
    }
    
    /**
     * 更新控制UI状态
     */
    updateControlUI() {
        const playBtn = document.getElementById('speech-play-btn');
        const pauseBtn = document.getElementById('speech-pause-btn');
        const stopBtn = document.getElementById('speech-stop-btn');
        
        if (playBtn && pauseBtn && stopBtn) {
            if (this.isPlaying) {
                playBtn.disabled = true;
                pauseBtn.disabled = false;
                stopBtn.disabled = false;
            } else {
                playBtn.disabled = false;
                pauseBtn.disabled = true;
                stopBtn.disabled = true;
            }
        }
    }
    
    /**
     * 获取当前设置
     */
    getSettings() {
        return { ...this.settings };
    }
    
    /**
     * 更新设置
     */
    updateSettings(newSettings) {
        this.settings = { ...this.settings, ...newSettings };
    }
}

// 全局实例
let textToSpeech;

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', () => {
    textToSpeech = new TextToSpeech();
});

// 导出供其他模块使用
if (typeof module !== 'undefined' && module.exports) {
    module.exports = TextToSpeech;
}