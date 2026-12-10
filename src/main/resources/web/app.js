'use strict';
const $ = id => document.getElementById(id);
const levels = [
  {name:'Brachiosaurus',rank:'BEGINNER',desc:'Addition & subtraction to 20',color:'#6b9e65',dark:'#356b4d',sky:'#dcebd0'},
  {name:'Stegosaurus',rank:'EXPLORER',desc:'Up to 100 · basic multiplication',color:'#d3a34e',dark:'#96733e',sky:'#f2dfb8'},
  {name:'Triceratops',rank:'CHALLENGER',desc:'Three-digit math · basic division',color:'#6d9ea3',dark:'#416f76',sky:'#d7e9e6'},
  {name:'Velociraptor',rank:'ADVANCED',desc:'Larger numbers · stronger facts',color:'#bd8a63',dark:'#8c5a43',sky:'#ecd9bb'},
  {name:'T. rex',rank:'MASTER',desc:'Four-digit math · advanced facts',color:'#a66d63',dark:'#743f43',sky:'#f1d9ca'}
];
const topics = [['Mixed','All available'],['ADD','+ Addition'],['SUB','− Subtraction'],['MUL','× Multiplication'],['DIV','÷ Division']];
let selected=1, topic='Mixed', state=null, busy=false, view='setup', historyToken=0, previewTimer, name='';
function escapeHtml(value){return String(value).replace(/[&<>"']/g,s=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[s]));}
function dinosaur(n){
  const l=levels[n-1];
  const body=`fill="${l.color}" stroke="${l.dark}" stroke-width="2.5" stroke-linejoin="round"`;
  const shadow=`fill="${l.dark}" opacity=".23"`;
  const face=(x,y)=>`<circle cx="${x}" cy="${y}" r="4.1" fill="#fff9e8"/><circle cx="${x+1}" cy="${y}" r="2" fill="#203b2c"/>`;
  const spot=(x,y,r)=>`<circle cx="${x}" cy="${y}" r="${r}" ${shadow}/>`;
  if(n===1) return `<g transform="translate(6 -4)"><path d="M75 103Q45 91 25 111Q49 108 66 122" ${body}/><path d="M83 131L79 151H91L98 130M130 132L129 151H142L149 126" ${body}/><path d="M69 116Q72 89 110 89Q128 88 138 96L156 48Q160 30 177 30Q191 31 194 43L190 51Q180 56 172 49L155 117Q150 139 110 139Q80 140 69 116Z" ${body}/><path d="M83 125Q115 135 146 119" fill="none" stroke="#f1e3b2" stroke-width="5" stroke-linecap="round" opacity=".5"/>${face(184,40)}${spot(97,104,7)}${spot(115,100,5)}${spot(132,111,8)}</g>`;
  if(n===2) return `<g><path d="M74 114Q48 106 32 119L43 108L31 98L55 103L75 94Z" ${body}/><path d="M86 126L78 150H92L103 127M134 129L135 150H149L155 123" ${body}/><path d="M70 111Q72 83 116 81Q147 83 160 105L176 112Q193 106 198 119L194 128L171 127Q150 142 110 138Q76 135 70 111Z" ${body}/><g fill="#ad6c3d" stroke="#845335" stroke-width="2"><path d="M79 96L67 67L93 83Z"/><path d="M93 85L91 49L117 81Z"/><path d="M117 81L130 48L141 89Z"/><path d="M141 92L163 67L159 104Z"/></g>${face(187,116)}${spot(91,112,6)}${spot(115,101,9)}${spot(139,113,6)}</g>`;
  if(n===3) return `<g><path d="M74 106Q41 99 27 124Q52 117 78 124" ${body}/><path d="M87 130L82 151H97L106 129M134 131L135 151H149L153 128" ${body}/><path d="M68 115Q69 86 113 85Q150 86 164 108Q177 131 150 139Q110 145 85 133Q70 129 68 115Z" ${body}/><path d="M150 122Q131 101 140 80Q145 67 157 72Q167 60 179 73Q191 70 194 84L191 119Z" fill="#4b8386" stroke="${l.dark}" stroke-width="2.5"/><path d="M166 104Q180 87 195 98L211 111L208 125L187 133L172 124Z" ${body}/><path d="M182 98L187 69L195 100M198 107L217 90L210 114" fill="#f6dfac" stroke="#967952" stroke-width="2"/>${face(194,107)}${spot(94,110,8)}${spot(118,103,6)}${spot(132,118,8)}</g>`;
  if(n===4) return `<g><path d="M86 106Q49 99 18 65Q43 111 79 127L116 120Z" ${body}/><path d="M109 119L98 137L114 147L104 150L88 141L95 120M139 119L153 137L147 151H162L165 137L150 113" ${body}/><path d="M78 111Q92 85 121 92L146 92L153 65Q161 50 182 55L207 67L205 81L181 84L165 118Q140 139 103 130Q86 128 78 111Z" ${body}/><path d="M156 105L177 112L184 100M174 111L186 115" fill="none" stroke="${l.dark}" stroke-width="4" stroke-linecap="round"/><path d="M91 99L77 82L101 92L101 77L116 92L126 78L140 92" fill="#e9d7aa" stroke="${l.dark}" stroke-width="2"/>${face(190,65)}${spot(113,108,7)}${spot(139,105,6)}<path d="M193 80L204 78" stroke="${l.dark}" stroke-width="2"/></g>`;
  return `<g><path d="M83 110Q47 100 18 76Q45 119 80 131L113 124Z" ${body}/><path d="M107 126L95 143L113 148L113 152H92L85 145L94 122M140 126L156 139L148 152H164L172 137L157 119" ${body}/><path d="M77 117Q76 88 113 81L145 85Q145 57 167 46Q189 39 210 51L224 70L219 86L194 91L184 118Q161 143 120 141Q88 138 77 117Z" ${body}/><path d="M157 109L180 116L189 107M180 116L188 119" stroke="${l.dark}" stroke-width="5" fill="none" stroke-linecap="round"/><path d="M193 80L219 76L216 85L205 89Z" fill="#703b3c"/><path d="M200 81L204 87L209 79L213 83L217 78" fill="#f6e5bc"/>${face(191,62)}${spot(104,103,9)}${spot(123,95,6)}${spot(140,111,7)}<path d="M167 54L183 50" stroke="${l.dark}" stroke-width="4" stroke-linecap="round"/></g>`;
}
function scene(n,hero=false){
  const l=levels[n-1];
  const palm=(x,y,s=1)=>`<g transform="translate(${x} ${y}) scale(${s})"><path d="M0 61Q7 30 1 0" fill="none" stroke="#628464" stroke-width="6"/><path d="M1 2Q-17 -11 -32 8Q-9 1 1 7Q-10 -14 2 -22Q11 -9 4 5Q21 -15 34 -3Q15 0 5 9Q28 3 35 18Q18 9 2 10" fill="#79966d"/></g>`;
  const art=`<rect width="240" height="160" fill="${l.sky}"/><circle cx="182" cy="32" r="20" fill="#fff4cb" opacity=".9"/><path d="M0 90L47 38L89 91L132 49L188 100L240 62V160H0Z" fill="#9ab49a" opacity=".45"/><path d="M0 112L63 68L103 112L152 79L240 114V160H0Z" fill="#7ea28a" opacity=".35"/>${palm(22,68,.85)}${palm(223,77,.65)}<path d="M0 140Q46 124 93 137T177 139T240 130V160H0Z" fill="#b6c294"/><ellipse cx="125" cy="149" rx="77" ry="9" fill="#597d60" opacity=".22"/>${dinosaur(n)}<g fill="#668e62" opacity=".85"><path d="M9 160Q-1 144 6 131Q9 150 14 155Q13 139 26 135Q20 153 17 160Z"/><path d="M221 160Q205 148 210 136Q220 150 226 156Q229 136 238 133L232 160Z"/></g>`;
  if(hero) return `<svg viewBox="0 0 500 280" preserveAspectRatio="xMidYMid slice" xmlns="http://www.w3.org/2000/svg"><defs><linearGradient id="heroFog" x2="1" y2="0"><stop stop-color="#153f31"/><stop offset="1" stop-color="#153f31" stop-opacity="0"/></linearGradient></defs><circle cx="375" cy="67" r="47" fill="#efcf83" opacity=".8"/><path d="M0 207L100 95L156 145L236 70L317 178L410 88L500 190V280H0Z" fill="#75936b" opacity=".7"/><path d="M0 219L130 150L220 205L318 131L500 203V280H0Z" fill="#5e865e"/><path d="M0 245Q135 206 269 236T500 230V280H0Z" fill="#a3ad6d"/>${palm(442,126,1.9)}${palm(109,155,1.4)}<g transform="translate(142 30) scale(1.65)">${dinosaur(5)}</g><path d="M0 280V220Q65 210 125 257Q182 221 254 280Z" fill="#36654a"/><path d="M500 280V214Q465 215 440 254Q400 222 353 280Z" fill="#315c43"/><rect width="175" height="280" fill="url(#heroFog)"/></svg>`;
  return `<svg viewBox="0 0 240 160" preserveAspectRatio="xMidYMid slice" xmlns="http://www.w3.org/2000/svg">${art}</svg>`;
}
function renderLevels(){
  $('levels').innerHTML=levels.map((l,i)=>`<button class="level${selected===i+1?' selected':''}" data-level="${i+1}" aria-pressed="${selected===i+1}"><span class="art">${scene(i+1)}</span><span class="label"><small>LEVEL ${i+1} · ${l.rank}</small><strong>${l.name}</strong><span class="desc">${l.desc}</span></span></button>`).join('');
  $('levels').querySelectorAll('button').forEach(b=>b.addEventListener('click',()=>{selected=Number(b.dataset.level); if(topics.findIndex(t=>t[0]===topic)>Math.min(4,selected+1))topic='Mixed';renderLevels();renderTopics();}));
}
function renderTopics(){
  $('topics').innerHTML=topics.slice(0,Math.min(4,selected+1)+1).map(([v,t])=>`<button class="topic${v===topic?' selected':''}" data-topic="${v}" aria-pressed="${v===topic}">${t}</button>`).join('');
  $('topics').querySelectorAll('button').forEach(b=>b.addEventListener('click',()=>{topic=b.dataset.topic;renderTopics();}));
}
async function api(path,params,post=true){
  const data=new URLSearchParams(params);
  const res=await fetch('/api/'+path+(post?'':'?'+data),post?{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:data}:{});
  const payload=await res.json(); if(!res.ok)throw Error(payload.error||'Unable to complete request.');return payload;
}
function error(message=''){ $('error').hidden=!message; $('error').textContent=message; }
function show(which){view=which;for(const id of ['setup','practice','results','history'])$(id).hidden=id!==which;document.querySelector('.hero').hidden=which!=='setup';$('nav-home').classList.toggle('active',which!=='history');$('nav-history').classList.toggle('active',which==='history');error();window.scrollTo(0,0);}
function profile(){ $('profile').textContent=name?name+' • Explorer':'Guest explorer'; }
function setBusy(flag){busy=flag;for(const id of ['start','answer-button','next','quit','again','see-history','nav-history','nav-home','back'])$(id).disabled=flag;}
async function perform(fn){if(busy)return;setBusy(true);error();try{await fn();}catch(e){error(e.message||'Could not connect to MathPath.');}finally{setBusy(false);}}
function stat(v,l){return `<div class="stat"><strong>${escapeHtml(v)}</strong><span>${escapeHtml(l)}</span></div>`;}
function historyStats(list){const avg=list.length?Math.round(list.reduce((n,r)=>n+r.firstCorrect,0)/list.reduce((n,r)=>n+r.total,0)*100)+'%':'—';return stat(list.length,'Expeditions completed')+stat(avg,'First-try accuracy')+stat(list.reduce((n,r)=>n+r.total,0),'Questions explored');}
function showResume(question) {
  $('resume').hidden = question == null;
  $('resume').textContent = question == null ? '' : `Saved expedition · Question ${question} of 10`;
  $('start').textContent = question == null ? 'Start expedition →' : 'Continue expedition →';
}
async function preview() {
  const token = ++historyToken;
  const input = $('name').value.trim();
  if (!input) {
    $('summary').hidden = true;
    showResume(null);
    return;
  }
  try {
    const data = await api('history', {name: input}, false);
    if (token !== historyToken || view !== 'setup') return;
    name = input;
    profile();
    $('summary').innerHTML = historyStats(data.history);
    $('summary').hidden = false;
    showResume(data.resumeQuestion);
  } catch (e) {
    if (token !== historyToken) return;
    $('summary').hidden = true;
    showResume(null);
  }
}
function renderPractice(){
  const s=state, l=levels[s.level-1];$('world').textContent=`Level ${s.level} · ${l.name}`;$('current-art').innerHTML=scene(s.level);
  $('counter').textContent=`Question ${s.number} of ${s.total}`;$('score').textContent=`${s.firstCorrect} first-try correct · ${s.rescued} rescued`;$('progress').style.width=(s.completed/s.total*100)+'%';$('attempt').textContent=s.resolved?'QUESTION COMPLETE':s.attempts?'SECOND ATTEMPT':'FIRST ATTEMPT';$('prompt').textContent=s.prompt+' = ?';
  $('answer-form').hidden=s.resolved;$('answer-button').textContent=s.attempts?'Try again →':'Check answer →';$('next').hidden=!s.resolved;$('next').textContent=s.finished?'See expedition results →':'Next question →';
  const f=$('feedback');f.hidden=!s.feedback;f.className='feedback '+(s.feedback==='HINT'?'hint':s.feedback==='SOLUTION'?'solution':'good');
  const title={HINT:'Not quite — here is a hint!',SOLUTION:'Let’s work it out',CORRECT:'Correct! Great discovery!',RETRY_CORRECT:'You got it on your second try!'}[s.feedback];
  if(s.feedback)f.innerHTML=`<strong>${title}</strong>${escapeHtml(s.message)}${s.resolved?' · Answer: '+s.answer:''}`;
  $('adapt').hidden=!s.downgraded;$('adapt').innerHTML=s.downgraded?`<strong>New trail unlocked for support</strong>Three first-try misses in a row. Your next question will be Level ${s.nextLevel} · ${levels[s.nextLevel-1].name}.${s.finished?' Your next expedition can begin at that level.':''}`:'';
  if(s.finished&&s.downgraded)$('adapt').innerHTML=`<strong>Recommended next world</strong>Three first-try misses in a row. Level ${s.nextLevel} · ${levels[s.nextLevel-1].name} is recommended for your next expedition.`;
  $('streak').innerHTML=[0,1,2].map(i=>`<span class="dot${i<s.streak?' on':''}"></span>`).join('')+`<small>${s.streak}/3 first-try misses</small>`;
  $('answer').value='';if(!s.resolved)$('answer').focus();else $('next').focus();
}
function renderResult(){const s=state,r=s.result; $('result-metrics').innerHTML=stat(r.accuracy+'%','First-try accuracy')+stat(r.rescued,'Correct after a hint')+stat(r.total-r.firstCorrect-r.rescued,'Worked examples');$('result-level').textContent=`Started in Level ${r.startLevel} · Finished with recommended Level ${r.endLevel} (${levels[r.endLevel-1].name}).`;const saved=$('saved');saved.className='saved'+(s.save.startsWith('Saved')?'':' failed');saved.innerHTML=`<strong>${escapeHtml(s.save)}</strong>Local file: ${escapeHtml(s.path)}`;selected=r.endLevel;topic='Mixed';renderLevels();renderTopics();show('results');}
function renderHistory(d){const list=d.history;$('history-stats').innerHTML=historyStats(list);const recent=list.slice(-10);$('chart').innerHTML=recent.length?`<div class="chart-bars">${recent.map((r,i)=>`<div class="bar-wrap"><strong>${r.accuracy}%</strong><div class="bar" style="height:${r.accuracy*.95}%"></div><span>#${list.length-recent.length+i+1}</span></div>`).join('')}</div>`:'<p>No expeditions yet. Your accuracy chart will appear after you complete a quiz.</p>';
  $('history-table').innerHTML=list.length?`<table><thead><tr><th>Date</th><th>Topic</th><th>Level</th><th>First try</th><th>After hint</th></tr></thead><tbody>${[...list].reverse().map(r=>`<tr><td>${escapeHtml(new Date(r.date).toLocaleString())}</td><td>${escapeHtml(topics.find(t=>t[0]===r.topic)?.[1]||r.topic)}</td><td>${r.startLevel} → ${r.endLevel}</td><td>${r.firstCorrect}/${r.total} (${r.accuracy}%)</td><td>${r.rescued}</td></tr>`).join('')}</tbody></table>`:'<p>No saved results for this explorer.</p>';
  $('path').innerHTML=`<strong>Local journal storage</strong>${escapeHtml(d.path)}<br>Completed quizzes are written here as CSV. No account or cloud connection is required.`;
}
async function closeSession(){if(state){await api('leave',{session:state.session});state=null;}}
$('hero-art').innerHTML=scene(5,true);renderLevels();renderTopics();$('name').addEventListener('input',()=>{
  clearTimeout(previewTimer);
  ++historyToken;
  $('summary').hidden=true;
  showResume(null);
  previewTimer=setTimeout(preview, 250);
});
$('start').addEventListener('click',()=>perform(async()=>{name=$('name').value.trim();if(!name)throw Error('Enter your explorer name first.');if(state)await api('leave',{session:state.session});state=await api('start',{name,level:selected,topic});profile();show('practice');renderPractice();}));
$('answer-form').addEventListener('submit',e=>{e.preventDefault();perform(async()=>{const value=$('answer').value.trim();if(!/^-?\d+$/.test(value))throw Error('Enter a whole number.');state=await api('answer',{session:state.session,answer:value});renderPractice();});});
$('next').addEventListener('click',()=>perform(async()=>{if(state.finished){renderResult();return;}state=await api('next',{session:state.session});renderPractice();}));
const home=()=>perform(async()=>{await closeSession();show('setup');await preview();});
const journal=()=>perform(async()=>{if(view==='setup')name=$('name').value.trim();if(!name)throw Error('Enter your explorer name before opening your journal.');await closeSession();const d=await api('history',{name},false);profile();show('history');renderHistory(d);});
$('quit').addEventListener('click',home);$('nav-home').addEventListener('click',home);$('back').addEventListener('click',home);$('again').addEventListener('click',home);$('nav-history').addEventListener('click',journal);$('see-history').addEventListener('click',journal);
