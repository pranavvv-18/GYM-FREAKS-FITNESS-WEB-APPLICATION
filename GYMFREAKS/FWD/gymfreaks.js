/**
 * gymfreaks.js — GYMFREAKS Elite Stealth App
 * Java Backend Class Equivalents:
 *   ExerciseManager  → Exercise library with video paths, muscle IDs, day IDs
 *   ScheduleManager  → Maps day-of-week to workout type
 *   HealthCalculator → BMI / BMR / TDEE
 *   PersonalBestTracker → PB storage + Red Flash trigger
 *   RestTimer        → Countdown with CSS animation
 */

'use strict';

/* ============================================================
   ExerciseManager.java equivalent
   Each exercise: name, videoPath, muscleID (SVG), dayID,
   formCues, commonMistakes, primaryMuscles, secondaryMuscles
   ============================================================ */
class ExerciseManager {
  constructor() {
    this.library = [
      // ── PUSH DAY (MON, THU) ─ dayID: [0,3] ─────────────
      {
        id: 1, dayIDs: [0, 3], name: 'Barbell Bench Press',
        muscleID: 'chest', tag: 'CHEST', category: 'Compound',
        videoPath: '/videos/bench_press.mp4', youtubeId: 'vcBig73ojpE',
        sets: '4×8', defaultWeight: 80,
        pb: null,
        primaryMuscles: ['chest'],
        secondaryMuscles: ['front-delt', 'tricep'],
        formCues: [
          'Retract and depress scapula before unracking',
          'Slight arch — maintain natural spine curve',
          'Bar path: touch low chest, press to over shoulders',
          'Drive feet hard into the floor for leg drive',
          'Squeeze the bar like you\'re trying to bend it'
        ],
        commonMistakes: [
          { title: 'Bouncing the bar', desc: 'Eliminates tension, injures sternum' },
          { title: 'Elbows at 90°', desc: 'Excessive shoulder impingement risk' },
          { title: 'Lifting butt off bench', desc: 'Reduces ROM, cheating the press' },
          { title: 'Uneven grip', desc: 'Creates lateral imbalance and bar rotation' }
        ]
      },
      {
        id: 2, dayIDs: [0, 3], name: 'Incline Dumbbell Press',
        muscleID: 'chest', tag: 'UPPER CHEST', category: 'Compound',
        videoPath: '/videos/incline_db_press.mp4', youtubeId: '8iPEnn-ltC8',
        sets: '4×10', defaultWeight: 30,
        pb: null,
        primaryMuscles: ['chest'],
        secondaryMuscles: ['front-delt', 'tricep'],
        formCues: [
          'Set bench to 30–45° — no higher or it becomes a shoulder press',
          'Neutral grip to start, rotate to pronated as you press',
          'Full stretch at bottom, powerful squeeze at top',
          'Keep elbows at 45–75° from torso throughout'
        ],
        commonMistakes: [
          { title: 'Bench too steep', desc: 'Shifts load entirely to anterior deltoid' },
          { title: 'Half reps', desc: 'Misses the crucial stretch at the bottom' },
          { title: 'Not touching chest', desc: 'Loses full pec activation' }
        ]
      },
      {
        id: 3, dayIDs: [0, 3], name: 'Overhead Press',
        muscleID: 'front-delt', tag: 'SHOULDERS', category: 'Compound',
        videoPath: '/videos/ohp.mp4', youtubeId: '2yjwXTZQDDI',
        sets: '4×6', defaultWeight: 60,
        pb: null,
        primaryMuscles: ['front-delt', 'side-delt'],
        secondaryMuscles: ['tricep', 'traps'],
        formCues: [
          'Brace core hard — imagine bracing for a punch',
          'Bar path: chin tucks back, bar presses overhead in a straight line',
          'Shrug into the bar at the top — full lockout',
          'Avoid excessive lumbar extension — ribs stay down'
        ],
        commonMistakes: [
          { title: 'Bar drifting forward', desc: 'Puts extra load on anterior delts, loses efficiency' },
          { title: 'Not locking out', desc: 'Misses tricep involvement and overhead stability' },
          { title: 'Hyperextending the back', desc: 'Dangerous compressive force on lumbar spine' }
        ]
      },
      {
        id: 4, dayIDs: [0, 3], name: 'Lateral Raises',
        muscleID: 'side-delt', tag: 'SIDE DELT', category: 'Isolation',
        videoPath: '/videos/lateral_raise.mp4', youtubeId: 'kDqklk1ZESo',
        sets: '4×15', defaultWeight: 12,
        pb: null,
        primaryMuscles: ['side-delt'],
        secondaryMuscles: ['traps'],
        formCues: [
          'Lead with elbows, not hands',
          'Slight internal rotation (pinky up) at top',
          'Stop at shoulder height — no higher',
          'Control the negative: 3 seconds down'
        ],
        commonMistakes: [
          { title: 'Using momentum', desc: 'Swinging removes all tension from lateral head' },
          { title: 'Going too heavy', desc: 'Traps dominate, delts get nothing' },
          { title: 'Raising too high', desc: 'Creates impingement above shoulder level' }
        ]
      },
      {
        id: 5, dayIDs: [0, 3], name: 'Tricep Pushdowns',
        muscleID: 'tricep', tag: 'TRICEPS', category: 'Isolation',
        videoPath: '/videos/tricep_pushdowns.mp4', youtubeId: 'vB5OHsJ3EME',
        sets: '3×12', defaultWeight: 40,
        pb: null,
        primaryMuscles: ['tricep'],
        secondaryMuscles: [],
        formCues: [
          'Elbows locked at sides throughout the movement',
          'Full lockout at bottom — squeeze hard for 1 second',
          'Controlled return — feel the stretch at top'
        ],
        commonMistakes: [
          { title: 'Elbows flaring out', desc: 'Converts to a chest/shoulder exercise' },
          { title: 'Partial reps', desc: 'Long head gets no stretch stimulus' },
          { title: 'Too heavy', desc: 'Technique breaks completely — use isolaton weights' }
        ]
      },
      {
        id: 6, dayIDs: [0, 3], name: 'Cable Chest Fly',
        muscleID: 'chest', tag: 'CHEST', category: 'Isolation',
        videoPath: '/videos/cable_fly.mp4', youtubeId: 'Iwe6AmxVf7o',
        sets: '3×15', defaultWeight: 15,
        pb: null,
        primaryMuscles: ['chest'],
        secondaryMuscles: ['front-delt'],
        formCues: [
          'Slight bend in elbows — maintain throughout',
          'Think about hugging a barrel — arc motion',
          'Squeeze pecs at the crossover point',
          'Full stretch at end of range — feel the pec elongate'
        ],
        commonMistakes: [
          { title: 'Pressing instead of flying', desc: 'Triceps take over, pecs disengage' },
          { title: 'Letting cables snap back', desc: 'Loses eccentric tension — where growth happens' }
        ]
      },

      // ── PULL DAY (TUE, FRI) ─ dayID: [1,4] ─────────────
      {
        id: 7, dayIDs: [1, 4], name: 'Deadlift',
        muscleID: 'lats', tag: 'BACK', category: 'Compound',
        videoPath: '/videos/deadlift.mp4', youtubeId: 'op9kVnSso6Q',
        sets: '4×5', defaultWeight: 140,
        pb: null,
        primaryMuscles: ['lats', 'traps'],
        secondaryMuscles: ['hamstrings', 'quads', 'rear-delt'],
        formCues: [
          'Bar over mid-foot — about 1 inch from shins',
          'Hinge at hips, grip just outside legs',
          'Chest up, lats engaged — "protect your armpits"',
          'Push the floor away — don\'t think of pulling',
          'Lock out glutes hard at the top'
        ],
        commonMistakes: [
          { title: 'Rounding the lower back', desc: 'Catastrophic injury risk under load' },
          { title: 'Bar drifting away', desc: 'Creates a lever that kills your back' },
          { title: 'Jerking the bar', desc: 'Slack in bar causes violent load spike' },
          { title: 'Hyperextending at top', desc: 'Shears the lumbar spine unnecessarily' }
        ]
      },
      {
        id: 8, dayIDs: [1, 4], name: 'Pull-ups / Weighted',
        muscleID: 'lats', tag: 'LATS', category: 'Compound',
        videoPath: '/videos/pullups.mp4', youtubeId: 'eGo4IYlbE5g',
        sets: '4×8', defaultWeight: 0,
        pb: null,
        primaryMuscles: ['lats'],
        secondaryMuscles: ['bicep', 'rear-delt'],
        formCues: [
          'Dead hang start — full scapular depression',
          'Drive elbows down and back — not just pulling arms',
          'Chin clearly over bar at the top',
          'Full extension at bottom — no half reps'
        ],
        commonMistakes: [
          { title: 'Kipping', desc: 'Uses momentum — removes lat engagement entirely' },
          { title: 'Short ROM', desc: 'Never reaching full hang loses 40% of muscle stretch' },
          { title: 'Crossed ankles with swing', desc: 'Creates lateral momentum, instability' }
        ]
      },
      {
        id: 9, dayIDs: [1, 4], name: 'Barbell Row',
        muscleID: 'lats', tag: 'BACK', category: 'Compound',
        videoPath: '/videos/bb_row.mp4', youtubeId: 'G8l_8chR5BE',
        sets: '4×8', defaultWeight: 80,
        pb: null,
        primaryMuscles: ['lats', 'rear-delt'],
        secondaryMuscles: ['bicep', 'traps'],
        formCues: [
          'Torso 45° or parallel to floor — pick your variation',
          'Pull to lower sternum, not belly button',
          'Lead with elbows — squeeze the hell out of your shoulder blades',
          'Full stretch at bottom — don\'t let weight swing down'
        ],
        commonMistakes: [
          { title: 'Torso bouncing', desc: 'Uses lower back as a lever, not the intended muscles' },
          { title: 'Too upright', desc: 'Becomes a shrug, not a row' },
          { title: 'Wide grip', desc: 'Limits range of motion and lat activation' }
        ]
      },
      {
        id: 10, dayIDs: [1, 4], name: 'Face Pulls',
        muscleID: 'rear-delt', tag: 'REAR DELT', category: 'Isolation',
        videoPath: '/videos/face_pulls.mp4', youtubeId: 'eIq5CB9JfKE',
        sets: '4×20', defaultWeight: 20,
        pb: null,
        primaryMuscles: ['rear-delt'],
        secondaryMuscles: ['traps'],
        formCues: [
          'Pull to face level — not chin, not chest',
          'External rotate — end position like a double bicep pose',
          'Elbows ABOVE the rope at end position',
          'Light weight, high reps, squeeze every rep'
        ],
        commonMistakes: [
          { title: 'Too heavy', desc: 'Traps and rhomboids dominate, rear delts do nothing' },
          { title: 'Pulling to neck/chin', desc: 'Wrong angle — removes rear delt from its line of pull' }
        ]
      },
      {
        id: 11, dayIDs: [1, 4], name: 'Barbell Curl',
        muscleID: 'bicep', tag: 'BICEPS', category: 'Isolation',
        videoPath: '/videos/bb_curl.mp4', youtubeId: 'kwG2ipFRgfo',
        sets: '4×10', defaultWeight: 40,
        pb: null,
        primaryMuscles: ['bicep'],
        secondaryMuscles: [],
        formCues: [
          'Elbows pinned at your sides — all reps',
          'Full extension at bottom — don\'t keep elbows bent',
          'Supinate wrist as you curl — pinkies out at top',
          'Slow 3-second negative'
        ],
        commonMistakes: [
          { title: 'Swinging the body', desc: 'Turns a curl into a hip thrust' },
          { title: 'Partial reps', desc: 'Short head gets no work at full extension' },
          { title: 'Elbows drifting forward', desc: 'Anterior deltoid does the work' }
        ]
      },
      {
        id: 12, dayIDs: [1, 4], name: 'Hammer Curls',
        muscleID: 'bicep', tag: 'BRACHIALIS', category: 'Isolation',
        videoPath: '/videos/hammer_curl.mp4', youtubeId: 'zC3nLlEvin4',
        sets: '3×12', defaultWeight: 20,
        pb: null,
        primaryMuscles: ['bicep'],
        secondaryMuscles: [],
        formCues: [
          'Neutral grip throughout — thumbs up',
          'Alternate or simultaneous — both are valid',
          'Squeeze brachialis at top — different peak than a regular curl',
          'No swinging — use strict form'
        ],
        commonMistakes: [
          { title: 'Turning into a regular curl', desc: 'Loses neutral grip advantage for brachialis' },
          { title: 'Too fast', desc: 'Momentum negates brachialis isolation' }
        ]
      },

      // ── LEG DAY (WED, SAT) ─ dayID: [2,5] ──────────────
      {
        id: 13, dayIDs: [2, 5], name: 'Barbell Squat',
        muscleID: 'quads', tag: 'QUADS', category: 'Compound',
        videoPath: '/videos/squat.mp4', youtubeId: 'ultWZbUMPL8',
        sets: '5×5', defaultWeight: 120,
        pb: null,
        primaryMuscles: ['quads'],
        secondaryMuscles: ['hamstrings', 'calves'],
        formCues: [
          'Bar on low bar position — across rear delts',
          'Hip width or slightly wider stance, toes flared ~30°',
          'Break at hips AND knees simultaneously',
          'Keep knees tracking over toes — push them out',
          'Hit depth: crease of hip below top of knee'
        ],
        commonMistakes: [
          { title: 'Good morning squat', desc: 'Hips rise first, bar tilts forward — spinal compression' },
          { title: 'Knee cave (valgus)', desc: 'Destroys knee joint — push knees out aggressively' },
          { title: 'High heels', desc: 'Indicates ankle mobility issue — use heel wedge or fix mobility' },
          { title: 'Quarter squats', desc: 'Half the muscle activation, all of the ego' }
        ]
      },
      {
        id: 14, dayIDs: [2, 5], name: 'Romanian Deadlift',
        muscleID: 'hamstrings', tag: 'HAMSTRINGS', category: 'Compound',
        videoPath: '/videos/rdl.mp4', youtubeId: 'JCXUYuzwNrM',
        sets: '4×10', defaultWeight: 80,
        pb: null,
        primaryMuscles: ['hamstrings'],
        secondaryMuscles: ['lats', 'traps'],
        formCues: [
          'Micro-bend in knees — locked through entire movement',
          'Hinge from hips — push them BACK',
          'Bar drags down the thighs — close to body',
          'Feel the hamstring stretch — go to just below knee level',
          'Drive hips forward to stand — squeeze glutes hard'
        ],
        commonMistakes: [
          { title: 'Bending the knees too much', desc: 'Turns into a regular deadlift — loses hamstring stretch' },
          { title: 'Bar drifting forward', desc: 'Puts dangerous stress on lower back' },
          { title: 'Not hinging enough', desc: 'No hip hinge = no hamstring load' }
        ]
      },
      {
        id: 15, dayIDs: [2, 5], name: 'Leg Press',
        muscleID: 'quads', tag: 'QUADS/GLUTES', category: 'Compound',
        videoPath: '/videos/leg_press.mp4', youtubeId: 'IZxyjW7MPJQ',
        sets: '4×12', defaultWeight: 160,
        pb: null,
        primaryMuscles: ['quads'],
        secondaryMuscles: ['hamstrings'],
        formCues: [
          'Feet shoulder width, mid-height on platform',
          'Don\'t lock out knees completely — maintain tension',
          'Full depth: thighs touch (or near) chest',
          'Never let lower back peel off the pad'
        ],
        commonMistakes: [
          { title: 'Knees caving', desc: 'Track knees over toes throughout movement' },
          { title: 'Partial reps with massive weight', desc: 'Ego lifting — no stimulus, potential knee buckling' },
          { title: 'Lower back rounding', desc: 'Lumbar flexion under load causes disc injury' }
        ]
      },
      {
        id: 16, dayIDs: [2, 5], name: 'Hip Thrust',
        muscleID: 'hamstrings', tag: 'GLUTES', category: 'Compound',
        videoPath: '/videos/hip_thrust.mp4', youtubeId: 'xDmFkJxPzeM',
        sets: '4×12', defaultWeight: 80,
        pb: null,
        primaryMuscles: ['hamstrings'],
        secondaryMuscles: ['quads'],
        formCues: [
          'Bench at shoulder blade height — not lower',
          'Bar padded and positioned at hip crease',
          'Drive through heels — toes can be slightly raised',
          'Full hip extension — glutes parallel to floor',
          'Posterior pelvic tilt at the top — maximize squeeze'
        ],
        commonMistakes: [
          { title: 'Hyperextending lumbar', desc: 'Back takes over instead of glutes' },
          { title: 'Feet too close/far', desc: 'Wrong foot position changes muscle emphasis' },
          { title: 'Not reaching full extension', desc: 'Glutes never fully contract' }
        ]
      },
      {
        id: 17, dayIDs: [2, 5], name: 'Leg Curl',
        muscleID: 'hamstrings', tag: 'HAMSTRINGS', category: 'Isolation',
        videoPath: '/videos/leg_curl.mp4', youtubeId: '1Tq3QdYUuHs',
        sets: '3×15', defaultWeight: 50,
        pb: null,
        primaryMuscles: ['hamstrings'],
        secondaryMuscles: [],
        formCues: [
          'Hips stay flat — no bridging',
          'Full range: near extension to full curl',
          'Squeeze hard at top, slow 3s return',
          'Dorsiflexed foot (toes up) increases bicep femoris activation'
        ],
        commonMistakes: [
          { title: 'Lifting hips', desc: 'Glutes assist, hamstrings get less work' },
          { title: 'Momentum', desc: 'Swinging reduces eccentric tension' }
        ]
      },
      {
        id: 18, dayIDs: [2, 5], name: 'Standing Calf Raise',
        muscleID: 'calves', tag: 'CALVES', category: 'Isolation',
        videoPath: '/videos/calf_raise.mp4', youtubeId: 'gwLzBJYoWlI',
        sets: '5×20', defaultWeight: 60,
        pb: null,
        primaryMuscles: ['calves'],
        secondaryMuscles: [],
        formCues: [
          'Full range: deep stretch at bottom, full plantarflexion at top',
          'Pause 1 second at top — calves respond to squeeze',
          'Straight leg = gastrocnemius; bent knee = soleus',
          'High volume: calves are stubborn — 15-30 reps works better'
        ],
        commonMistakes: [
          { title: 'Short range of motion', desc: 'Calves get zero stretch — the growth stimulus' },
          { title: 'Bouncing at bottom', desc: 'Removes eccentric tension and risks Achilles' }
        ]
      },
    ];

    // Build day-indexed map
    this.dayMap = {};
    for (let d = 0; d < 7; d++) {
      this.dayMap[d] = this.library.filter(e => e.dayIDs.includes(d));
    }
  }

  getExercisesForDay(dayIndex) { return this.dayMap[dayIndex] || []; }
  getExerciseById(id) { return this.library.find(e => e.id === id) || null; }
  getExercisesByMuscle(muscleID) { return this.library.filter(e => e.primaryMuscles.includes(muscleID)); }
}

/* ============================================================
   ScheduleManager.java equivalent
   Maps day-of-week to workout metadata
   ============================================================ */
class ScheduleManager {
  static SCHEDULE = [
    { day: 'MONDAY',    shortDay: 'MON', type: 'PUSH DAY',  muscles: 'Chest · Shoulders · Triceps', intensity: 'HIGH INTENSITY', exercises: 6, duration: 75, emoji: '🔴' },
    { day: 'TUESDAY',   shortDay: 'TUE', type: 'PULL DAY',  muscles: 'Back · Biceps · Rear Delts',  intensity: 'HIGH INTENSITY', exercises: 6, duration: 70, emoji: '🟠' },
    { day: 'WEDNESDAY', shortDay: 'WED', type: 'LEG DAY',   muscles: 'Quads · Hams · Glutes · Calves', intensity: 'EXTREME',    exercises: 6, duration: 85, emoji: '🔴' },
    { day: 'THURSDAY',  shortDay: 'THU', type: 'PUSH DAY',  muscles: 'Chest · Shoulders · Triceps', intensity: 'HIGH INTENSITY', exercises: 6, duration: 70, emoji: '🟠' },
    { day: 'FRIDAY',    shortDay: 'FRI', type: 'PULL DAY',  muscles: 'Back · Biceps · Rear Delts',  intensity: 'HIGH INTENSITY', exercises: 6, duration: 70, emoji: '🟠' },
    { day: 'SATURDAY',  shortDay: 'SAT', type: 'LEG DAY',   muscles: 'Quads · Hams · Glutes · Calves', intensity: 'HIGH INTENSITY', exercises: 6, duration: 80, emoji: '🔴' },
    { day: 'SUNDAY',    shortDay: 'SUN', type: 'REST DAY',  muscles: 'Active Recovery · Mobility',  intensity: 'RECOVERY',      exercises: 0, duration: 0, emoji: '⚪' },
  ];

  static getTodayIndex() { return (new Date().getDay() + 6) % 7; } // Mon=0
  static getForDay(index) { return this.SCHEDULE[index]; }
  static getAll() { return this.SCHEDULE; }
}

/* ============================================================
   HealthCalculator.java equivalent
   ============================================================ */
class HealthCalculator {
  static computeBMI(weightKg, heightCm) {
    const hm = heightCm / 100;
    return Math.round((weightKg / (hm * hm)) * 10) / 10;
  }
  static getBMICategory(bmi) {
    if (bmi < 18.5) return ['UNDERWEIGHT', 'underweight'];
    if (bmi < 25.0) return ['NORMAL', 'normal'];
    if (bmi < 30.0) return ['OVERWEIGHT', 'overweight'];
    return ['OBESE', 'obese'];
  }
  static computeBMR(weightKg, heightCm, age) {
    return Math.round((10 * weightKg) + (6.25 * heightCm) - (5 * age) + 5);
  }
  static computeTDEE(weightKg, heightCm, age, activity) {
    return Math.round(this.computeBMR(weightKg, heightCm, age) * activity);
  }
  static getCalorieGoal(tdee, mode) {
    if (mode === 'cut')  return tdee - 450;
    if (mode === 'bulk') return tdee + 300;
    return tdee;
  }
}

/* ============================================================
   PersonalBestTracker.java equivalent
   ============================================================ */
class PersonalBestTracker {
  constructor() {
    try { this.bests = JSON.parse(sessionStorage.getItem('gf_pbs') || '{}'); }
    catch { this.bests = {}; }
    try { this.logs  = JSON.parse(sessionStorage.getItem('gf_logs') || '[]'); }
    catch { this.logs  = []; }
  }
  _save() {
    try { sessionStorage.setItem('gf_pbs', JSON.stringify(this.bests)); sessionStorage.setItem('gf_logs', JSON.stringify(this.logs)); }
    catch {}
  }
  logSet(exerciseName, weightKg, reps) {
    const entry = { exercise: exerciseName, weight: weightKg, reps, ts: Date.now() };
    this.logs.push(entry);
    const current = this.bests[exerciseName];
    const isNewPB = !current || weightKg > current.weight;
    if (isNewPB) this.bests[exerciseName] = { weight: weightKg, reps, ts: entry.ts };
    this._save();
    return { isNewPB, prevPB: current ? current.weight : null };
  }
  getPB(name) { return this.bests[name] || null; }
  getTodayLogs(name) {
    const today = new Date().toDateString();
    return this.logs.filter(l => l.exercise === name && new Date(l.ts).toDateString() === today);
  }
}

/* ============================================================
   RestTimer.java equivalent
   ============================================================ */
class RestTimer {
  constructor(displayEl, progressEl, doneEl, btnEl) {
    this.display  = displayEl;
    this.progress = progressEl;
    this.doneEl   = doneEl;
    this.btnEl    = btnEl;
    this.total    = 120;
    this.remaining= 120;
    this.interval = null;
    this.running  = false;
    this.CIRC     = 534; // 2π × 85
  }
  setDuration(s) {
    this.stop(); this.total = this.remaining = s;
    this._draw(); this._updateDisplay();
    if (this.doneEl) this.doneEl.style.display = 'none';
    if (this.btnEl)  { this.btnEl.textContent = '▶ START'; this.btnEl.classList.remove('running'); }
  }
  toggle() { this.running ? this.stop() : this.start(); }
  start() {
    if (this.remaining <= 0) this.setDuration(this.total);
    this.running = true;
    if (this.btnEl) { this.btnEl.textContent = '⏸ PAUSE'; this.btnEl.classList.add('running'); }
    if (this.doneEl) this.doneEl.style.display = 'none';
    this.interval = setInterval(() => this._tick(), 1000);
  }
  stop() {
    clearInterval(this.interval); this.running = false;
    if (this.btnEl) { this.btnEl.textContent = '▶ START'; this.btnEl.classList.remove('running'); }
  }
  _tick() {
    this.remaining = Math.max(0, this.remaining - 1);
    this._draw(); this._updateDisplay();
    if (this.remaining === 0) { this.stop(); this._complete(); }
  }
  _draw() {
    if (!this.progress) return;
    const frac = this.total > 0 ? this.remaining / this.total : 0;
    this.progress.style.strokeDashoffset = this.CIRC * (1 - frac);
  }
  _updateDisplay() {
    const m = String(Math.floor(this.remaining / 60)).padStart(2, '0');
    const s = String(this.remaining % 60).padStart(2, '0');
    if (this.display) this.display.textContent = `${m}:${s}`;
  }
  _complete() {
    if (this.doneEl) this.doneEl.style.display = 'block';
    if (this.btnEl)  this.btnEl.textContent = '↺ RESTART';
    document.body.classList.add('pb-flash-active');
    setTimeout(() => document.body.classList.remove('pb-flash-active'), 1600);
  }
}

/* ============================================================
   GLOBAL STATE
   ============================================================ */
const exMgr     = new ExerciseManager();
const pbTracker = new PersonalBestTracker();
let   goalMode  = 'maintain';
let   selectedDay = ScheduleManager.getTodayIndex();
let   currentExercise = null;
let   restTimer = null;
let   theaterMode = false;

/* ============================================================
   SPLASH SCREEN
   ============================================================ */
function runSplash() {
  const splash = document.getElementById('splashScreen');
  const bar    = document.getElementById('splashBarFill');
  let   pct    = 0;
  const iv = setInterval(() => {
    pct += Math.random() * 12 + 4;
    if (pct > 100) pct = 100;
    if (bar) bar.style.width = pct + '%';
    if (pct >= 100) {
      clearInterval(iv);
      setTimeout(() => {
        splash.style.transition = 'opacity 0.6s ease, transform 0.6s ease';
        splash.style.opacity = '0';
        splash.style.transform = 'scale(1.05)';
        setTimeout(() => { splash.style.display = 'none'; initApp(); }, 600);
      }, 400);
    }
  }, 80);
}

/* ============================================================
   APP INIT
   ============================================================ */
function initApp() {
  renderDayExercises(selectedDay);
  renderSchedule();
  renderHeatmap();
  calcHealth();
  setupScrollReveal();
  buildMuscleSelector();
  highlightTodayDay();
  // Pulse Arnold logo when active workout
  const arnoldNav = document.getElementById('navArnold');
  if (arnoldNav) arnoldNav.classList.add('pulsing');
  // Init rest timer
  restTimer = new RestTimer(
    document.getElementById('tmbTime'),
    document.getElementById('tmbProg'),
    document.getElementById('tmbDone'),
    document.getElementById('tmbStart')
  );
}

/* ============================================================
   DAY SELECTION
   ============================================================ */
function selectDay(dayIndex) {
  selectedDay = dayIndex;
  document.querySelectorAll('.day-btn').forEach(b => b.classList.toggle('active', parseInt(b.dataset.day) === dayIndex));
  const sched = ScheduleManager.getForDay(dayIndex);
  document.getElementById('dayHeroLabel').textContent    = sched.day;
  document.getElementById('dayHeroTitle').textContent    = sched.type;
  document.getElementById('dayHeroMuscles').textContent  = sched.muscles;
  document.getElementById('dayHeroIntensity').textContent= sched.intensity;
  renderDayExercises(dayIndex);
  updateMuscleLegend(dayIndex);
}

function highlightTodayDay() {
  const today = ScheduleManager.getTodayIndex();
  selectDay(today);
}

/* ============================================================
   EXERCISE GRID RENDER
   ============================================================ */
function renderDayExercises(dayIndex) {
  const grid = document.getElementById('exercisesGrid');
  if (!grid) return;
  const exercises = exMgr.getExercisesForDay(dayIndex);

  if (exercises.length === 0) {
    grid.innerHTML = `<div style="grid-column:1/-1;text-align:center;padding:60px;font-family:var(--font-display);font-size:24px;letter-spacing:4px;color:#333;">REST DAY — RECOVER &amp; GROW</div>`;
    return;
  }

  grid.innerHTML = exercises.map((ex, i) => {
    const pb = pbTracker.getPB(ex.name);
    const todayLogs = pbTracker.getTodayLogs(ex.name);
    const setsDone = todayLogs.length;
    const setsTotal = parseInt(ex.sets.split('×')[0]);
    const progress = setsTotal > 0 ? (setsDone / setsTotal) * 100 : 0;
    const setsPills = Array.from({length: setsTotal}, (_, k) =>
      `<span class="set-pill ${k < setsDone ? 'done' : ''}">${ex.sets.split('×')[1]} reps</span>`
    ).join('');

    return `
    <div class="ex-card" data-id="${ex.id}" onclick="openExModal(${ex.id})" style="transition-delay:${i * 80}ms">
      <div class="ex-card-video-wrap">
        ${ex.youtubeId
          ? `<div class="ex-yt-thumb" style="background-image:url('https://img.youtube.com/vi/${ex.youtubeId}/hqdefault.jpg')">
               <div class="ex-yt-play-btn"><span>▶</span></div>
             </div>`
          : `<video muted loop preload="none" src="${ex.videoPath}" onmouseenter="this.play()" onmouseleave="this.pause();this.currentTime=0"></video>`
        }
        <div class="ex-card-shimmer">
          <div class="ex-play-icon">▶</div>
          <span style="font-family:var(--font-mono);font-size:10px;letter-spacing:2px;color:#444;z-index:1">HOVER TO PREVIEW</span>
        </div>
        <span class="ex-muscle-tag">${ex.tag}</span>
      </div>
      <div class="ex-card-body">
        <div class="ex-card-name">${ex.name}</div>
        <div class="ex-card-cue">${ex.formCues[0]}</div>
        <div class="ex-card-sets">${setsPills}</div>
        <div class="ex-card-progress"><div class="ex-card-progress-fill" style="width:${progress}%"></div></div>
        ${pb ? `<div class="ex-card-pb">🏆 PB: ${pb.weight}kg</div>` : ''}
      </div>
    </div>`;
  }).join('');

  // Trigger scroll reveal
  requestAnimationFrame(() => {
    document.querySelectorAll('.ex-card').forEach((card, i) => {
      setTimeout(() => card.classList.add('revealed'), 100 + i * 80);
    });
  });

  updateMuscleLegend(dayIndex);
}

/* ============================================================
   MUSCLE MAP
   ============================================================ */
function buildMuscleSelector() {
  const muscles = ['chest', 'front-delt', 'side-delt', 'rear-delt', 'lats', 'traps', 'bicep', 'tricep', 'quads', 'hamstrings', 'calves', 'abs'];
  const labels  = { 'chest':'Chest','front-delt':'Front Delt','side-delt':'Side Delt','rear-delt':'Rear Delt','lats':'Lats','traps':'Traps','bicep':'Biceps','tricep':'Triceps','quads':'Quads','hamstrings':'Hamstrings','calves':'Calves','abs':'Core' };
  const sel = document.getElementById('muscleSelector');
  if (!sel) return;
  sel.innerHTML = muscles.map(m => `<button class="muscle-sel-btn" onclick="selectMuscle('${m}')">${labels[m]}</button>`).join('');
}

function selectMuscle(muscleID) {
  // Reset all
  document.querySelectorAll('.mp').forEach(el => { el.classList.remove('active-primary','active-secondary'); });
  document.querySelectorAll('.muscle-sel-btn').forEach(b => b.classList.remove('active'));

  // Highlight SVG elements
  const muscleMap = {
    'chest':       ['mp-chest'],
    'front-delt':  ['mp-fdelt-l','mp-fdelt-r'],
    'side-delt':   ['mp-sdelt-l','mp-sdelt-r'],
    'rear-delt':   ['mp-rdelt-l','mp-rdelt-r'],
    'lats':        ['mp-lat-l','mp-lat-r'],
    'traps':       ['mp-trap'],
    'bicep':       ['mp-bicep-l','mp-bicep-r'],
    'tricep':      ['mp-tricep-l','mp-tricep-r'],
    'quads':       ['mp-quad-l','mp-quad-r'],
    'hamstrings':  ['mp-ham-l','mp-ham-r'],
    'calves':      ['mp-calf-l','mp-calf-r'],
    'abs':         ['mp-abs1','mp-abs2','mp-abs3','mp-abs4','mp-abs5','mp-abs6']
  };
  (muscleMap[muscleID] || []).forEach(id => {
    const el = document.getElementById(id);
    if (el) el.classList.add('active-primary');
  });

  // Find secondaries (other exercises that use this as secondary)
  const exs = exMgr.library.filter(e => e.secondaryMuscles.includes(muscleID));
  exs.forEach(e => {
    e.primaryMuscles.forEach(pm => {
      (muscleMap[pm] || []).forEach(id => {
        const el = document.getElementById(id);
        if (el && !el.classList.contains('active-primary')) el.classList.add('active-secondary');
      });
    });
  });

  // Update sub text
  document.getElementById('muscleMapSub').textContent = muscleID.replace('-',' ').toUpperCase() + ' — IGNITED';
  // Highlight button
  const btn = [...document.querySelectorAll('.muscle-sel-btn')].find(b => b.textContent.toLowerCase().includes(muscleID.replace('-delt','').replace('-','').substring(0,4)));
  if (btn) btn.classList.add('active');
}

function activateMuscleForExercise(exercise) {
  document.querySelectorAll('.mp').forEach(el => el.classList.remove('active-primary','active-secondary'));
  const muscleMap = {
    'chest':       ['mp-chest'],
    'front-delt':  ['mp-fdelt-l','mp-fdelt-r'],
    'side-delt':   ['mp-sdelt-l','mp-sdelt-r'],
    'rear-delt':   ['mp-rdelt-l','mp-rdelt-r'],
    'lats':        ['mp-lat-l','mp-lat-r'],
    'traps':       ['mp-trap'],
    'bicep':       ['mp-bicep-l','mp-bicep-r'],
    'tricep':      ['mp-tricep-l','mp-tricep-r'],
    'quads':       ['mp-quad-l','mp-quad-r'],
    'hamstrings':  ['mp-ham-l','mp-ham-r'],
    'calves':      ['mp-calf-l','mp-calf-r'],
    'abs':         ['mp-abs1','mp-abs2','mp-abs3','mp-abs4','mp-abs5','mp-abs6']
  };
  exercise.primaryMuscles.forEach(m => (muscleMap[m]||[]).forEach(id => { const el=document.getElementById(id); if(el) el.classList.add('active-primary'); }));
  exercise.secondaryMuscles.forEach(m => (muscleMap[m]||[]).forEach(id => { const el=document.getElementById(id); if(el&&!el.classList.contains('active-primary')) el.classList.add('active-secondary'); }));
}

function updateMuscleLegend(dayIndex) {
  const exercises = exMgr.getExercisesForDay(dayIndex);
  const primaries = [...new Set(exercises.flatMap(e => e.primaryMuscles))];
  const secondaries = [...new Set(exercises.flatMap(e => e.secondaryMuscles).filter(m => !primaries.includes(m)))];
  const list = document.getElementById('muscleLegendList');
  if (!list) return;
  const labels = {'chest':'Chest','front-delt':'Front Deltoid','side-delt':'Side Deltoid','rear-delt':'Rear Deltoid','lats':'Latissimus Dorsi','traps':'Trapezius','bicep':'Biceps','tricep':'Triceps','quads':'Quadriceps','hamstrings':'Hamstrings','calves':'Calves','abs':'Core'};
  list.innerHTML = [
    ...primaries.map(m => `<div class="legend-item-row"><div class="legend-dot-r"></div>${labels[m]||m}</div>`),
    ...secondaries.map(m => `<div class="legend-item-row"><div class="legend-dot-s"></div>${labels[m]||m} <span style="font-size:10px;color:#444;font-family:var(--font-mono)"> secondary</span></div>`)
  ].join('');

  // Auto-highlight for first exercise
  if (exercises.length > 0) activateMuscleForExercise(exercises[0]);
}

/* ============================================================
   EXERCISE MODAL
   ============================================================ */
function openExModal(exId) {
  const ex = exMgr.getExerciseById(exId);
  if (!ex) return;
  currentExercise = ex;

  document.getElementById('exerciseModal').style.display = 'flex';
  document.getElementById('evName').textContent       = ex.name;
  document.getElementById('exModalName').textContent  = ex.name;
  document.getElementById('exModalGroup').textContent = `${ex.tag} · ${ex.category} · PRIMARY`;
  document.getElementById('exModalTag').textContent   = ex.tag;
  document.getElementById('exercisePageTitle')?.setAttribute && null;

  // Video
  const vid = document.getElementById('exVideo');
  const ph  = document.getElementById('exVideoPlaceholder');
  // Remove any leftover YouTube iframe from previous open
  const oldIframe = document.getElementById('exYoutubeFrame');
  if (oldIframe) oldIframe.remove();
  vid.style.display = 'none';
  ph.style.display  = 'flex';

  // Store youtube id for when user clicks play
  vid._youtubeId = ex.youtubeId || null;
  vid.src = '';

  // Show YouTube thumbnail in placeholder if available
  if (ex.youtubeId) {
    ph.style.backgroundImage = `url('https://img.youtube.com/vi/${ex.youtubeId}/hqdefault.jpg')`;
    ph.style.backgroundSize = 'cover';
    ph.style.backgroundPosition = 'center';
  } else {
    ph.style.backgroundImage = '';
    ph.style.backgroundSize = '';
  }

  // Form cues
  document.getElementById('exCuesList').innerHTML = ex.formCues.map(c => `<li>${c}</li>`).join('');

  // Common mistakes
  document.getElementById('exMistakesList').innerHTML = ex.commonMistakes.map(m => `
    <div class="ex-mistake-item">
      <span class="ex-mistake-x">✕</span>
      <div class="ex-mistake-text">
        <strong>${m.title}</strong>
        <span>${m.desc}</span>
      </div>
    </div>`).join('');

  // Mini muscle chips
  const allLabels = {'chest':'CHEST','front-delt':'FRONT DELT','side-delt':'SIDE DELT','rear-delt':'REAR DELT','lats':'LATS','traps':'TRAPS','bicep':'BICEPS','tricep':'TRICEPS','quads':'QUADS','hamstrings':'HAMSTRINGS','calves':'CALVES','abs':'CORE'};
  document.getElementById('miniMuscleChips').innerHTML = [
    ...ex.primaryMuscles.map(m => `<span class="mm-chip">${allLabels[m]||m}</span>`),
    ...ex.secondaryMuscles.map(m => `<span class="mm-chip secondary">${allLabels[m]||m}</span>`)
  ].join('');

  // PB
  const pb = pbTracker.getPB(ex.name);
  document.getElementById('pbWeight').textContent = pb ? `${pb.weight} KG` : '— KG';

  // Log history reset
  document.getElementById('lsHistory').innerHTML = '';
  document.getElementById('lsWeight').value = ex.defaultWeight;

  // Highlight muscles on map
  activateMuscleForExercise(ex);
}

function closeExModal() {
  document.getElementById('exerciseModal').style.display = 'none';
  if (theaterMode) toggleTheater();
  const vid = document.getElementById('exVideo');
  if (vid) { vid.pause(); vid.src = ''; }
  // Remove any YouTube iframe
  const iframe = document.getElementById('exYoutubeFrame');
  if (iframe) iframe.remove();
}

function playExVideo() {
  const placeholder = document.getElementById('exVideoPlaceholder');
  const vid = document.getElementById('exVideo');
  placeholder.style.display = 'none';

  if (vid._youtubeId) {
    const iframe = document.createElement('iframe');
    iframe.id = 'exYoutubeFrame';
    iframe.width  = '100%';
    iframe.height = '100%';
    iframe.style.cssText = 'border:none;border-radius:4px;display:block;';
    iframe.allow = 'accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share';
    iframe.allowFullscreen = true;
    iframe.src = `https://www.youtube.com/embed/${vid._youtubeId}?autoplay=1&rel=0&modestbranding=1`;
    vid.parentNode.insertBefore(iframe, vid);
    vid.style.display = 'none';
  } else {
    vid.style.display = 'block';
    vid.play().catch(() => {});
  }
}

function toggleTheater() {
  theaterMode = !theaterMode;
  document.body.classList.toggle('theater-mode', theaterMode);
  document.getElementById('theaterBtn').textContent = theaterMode ? '⊞ EXIT THEATER' : '⊞ THEATER MODE';
}

/* ============================================================
   LOG SET
   ============================================================ */
function logSet() {
  if (!currentExercise) return;
  const weight = parseFloat(document.getElementById('lsWeight')?.value) || 0;
  const reps   = parseInt(document.getElementById('lsReps')?.value)    || 0;
  if (!weight || !reps) return;

  const { isNewPB } = pbTracker.logSet(currentExercise.name, weight, reps);
  const history     = document.getElementById('lsHistory');
  const todayLogs   = pbTracker.getTodayLogs(currentExercise.name);

  const row = document.createElement('div');
  row.className = 'ls-row-logged';
  row.innerHTML = `<span>SET ${todayLogs.length} — ${weight}kg × ${reps}</span><span>${(weight*reps).toFixed(0)} vol</span>${isNewPB ? '<span class="ls-pb-flag">🏆 PB!</span>' : ''}`;
  if (isNewPB) row.style.borderColor = '#ffd700';
  history.appendChild(row);

  // Update PB display
  const pb = pbTracker.getPB(currentExercise.name);
  if (pb) document.getElementById('pbWeight').textContent = `${pb.weight} KG`;

  // New PB flash animation
  if (isNewPB) triggerPBFlash(weight);

  // Auto-start rest timer
  openTimerModal();
  restTimer.setDuration(120);
  restTimer.start();

  // Re-render card
  renderDayExercises(selectedDay);
}

function triggerPBFlash(weight) {
  const overlay = document.getElementById('pbFlash');
  document.getElementById('pbFlashWeight').textContent = `${weight} KG`;
  overlay.style.display = 'flex';
  document.body.classList.add('pb-flash-active');
  setTimeout(() => {
    overlay.style.display = 'none';
    document.body.classList.remove('pb-flash-active');
  }, 2800);
}

/* ============================================================
   REST TIMER MODAL
   ============================================================ */
function openTimerModal() {
  document.getElementById('timerModal').style.display = 'flex';
}
function closeTimerModal() {
  document.getElementById('timerModal').style.display = 'none';
  if (restTimer) restTimer.stop();
}
function setTimer(s) {
  if (restTimer) restTimer.setDuration(s);
  document.querySelectorAll('.tmb-presets button').forEach(b => b.classList.remove('active'));
  event.target.classList.add('active');
}
function toggleTimer() {
  if (restTimer) restTimer.toggle();
}

/* ============================================================
   HEALTH CALCULATOR
   ============================================================ */
function calcHealth() {
  const h = parseFloat(document.getElementById('sHeight')?.value) || 178;
  const w = parseFloat(document.getElementById('sWeight')?.value) || 82;
  const a = parseInt(document.getElementById('sAge')?.value)      || 27;
  const act = parseFloat(document.getElementById('sActivity')?.value) || 1.55;

  const bmi  = HealthCalculator.computeBMI(w, h);
  const bmr  = HealthCalculator.computeBMR(w, h, a);
  const tdee = HealthCalculator.computeTDEE(w, h, a, act);
  const goal = HealthCalculator.getCalorieGoal(tdee, goalMode);
  const [catLabel, catClass] = HealthCalculator.getBMICategory(bmi);

  const set = (id, v) => { const el = document.getElementById(id); if (el) el.textContent = v; };
  set('rBMI', bmi.toFixed(1));
  set('rBMR', bmr.toLocaleString());
  set('rTDEE', tdee.toLocaleString());
  set('rGoal', goal.toLocaleString());

  const badge = document.getElementById('rBMIBadge');
  if (badge) { badge.textContent = catLabel; badge.className = `hr-badge ${catClass}`; }
  const tdeeEl = document.getElementById('rTDEE');
  if (tdeeEl) tdeeEl.className = 'hr-value accent';
}

function setGoalMode(mode) {
  goalMode = mode;
  document.querySelectorAll('.goal-btn').forEach(b => b.classList.toggle('active', b.textContent.toLowerCase().startsWith(mode)));
  calcHealth();
}

/* ============================================================
   LOG PB (Stats section)
   ============================================================ */
function logPB() {
  const name   = document.getElementById('pbExercise')?.value?.trim();
  const weight = parseFloat(document.getElementById('pbWeight')?.value) || 0;
  const reps   = parseInt(document.getElementById('pbReps')?.value)     || 0;
  if (!name || !weight) return;

  const { isNewPB } = pbTracker.logSet(name, weight, reps);
  if (isNewPB) triggerPBFlash(weight);

  // Prepend to HOF list
  const list = document.getElementById('hofList');
  if (list) {
    const row = document.createElement('div');
    row.className = 'hof-row new-pb';
    row.innerHTML = `<span class="hof-rank">NEW</span><span class="hof-ex">${name}</span><span class="hof-wt">${weight} kg</span><span class="hof-dt">Today</span>`;
    list.prepend(row);
  }
  document.getElementById('pbExercise').value = '';
  document.getElementById('pbWeight').value   = '';
  document.getElementById('pbReps').value     = '';
}

/* ============================================================
   SCHEDULE RENDER
   ============================================================ */
function renderSchedule() {
  const grid  = document.getElementById('scheduleGrid');
  if (!grid) return;
  const today = ScheduleManager.getTodayIndex();
  grid.innerHTML = ScheduleManager.getAll().map((s, i) => `
    <div class="sched-card ${i === today ? 'today' : ''}">
      <div class="sched-day">${s.shortDay}</div>
      <div class="sched-type ${s.type === 'REST DAY' ? 'sched-rest' : ''}">${s.type}</div>
      <div class="sched-muscles">${s.muscles}</div>
    </div>`).join('');
}

/* ============================================================
   HEATMAP RENDER
   ============================================================ */
function renderHeatmap() {
  const grid = document.getElementById('heatmapGrid');
  if (!grid) return;
  grid.innerHTML = '';
  const today = ScheduleManager.getTodayIndex();
  for (let w = 0; w < 12; w++) {
    for (let d = 0; d < 7; d++) {
      const idx = w * 7 + d;
      const total = 84;
      const div   = document.createElement('div');
      let level;
      if (idx > total - 2) { level = 'l0'; }
      else {
        const r = Math.random();
        level = r < 0.15 ? 'l0' : r < 0.35 ? 'l1' : r < 0.6 ? 'l2' : r < 0.8 ? 'l3' : 'l4';
        if (w >= 10) level = (Math.random() > 0.25) ? 'l4' : 'l3'; // recent weeks active
      }
      div.className = `hh ${level}`;
      div.title     = `W${w+1} D${d+1}`;
      grid.appendChild(div);
    }
  }
}

/* ============================================================
   SCROLL REVEAL — IntersectionObserver
   ============================================================ */
function setupScrollReveal() {
  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.classList.add('revealed');
        observer.unobserve(entry.target);
      }
    });
  }, { threshold: 0.1, rootMargin: '0px 0px -40px 0px' });

  document.querySelectorAll('.ex-card').forEach(el => observer.observe(el));
}

/* ============================================================
   SECTION NAVIGATION
   ============================================================ */
function showSection(name) {
  document.querySelectorAll('.app-section').forEach(s => s.classList.remove('active'));
  document.querySelectorAll('.nav-icon-btn').forEach(b => b.classList.remove('active'));
  document.getElementById(`section${name.charAt(0).toUpperCase()+name.slice(1)}`)?.classList.add('active');
  document.getElementById(`nav${name.charAt(0).toUpperCase()+name.slice(1)}`)?.classList.add('active');

  // Trigger scroll reveal after section switch
  setTimeout(setupScrollReveal, 100);
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

function scrollToTop() {
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

/* ============================================================
   BOOT
   ============================================================ */
document.addEventListener('DOMContentLoaded', () => {
  if ('Notification' in window && Notification.permission === 'default') {
    Notification.requestPermission();
  }
  runSplash();
});