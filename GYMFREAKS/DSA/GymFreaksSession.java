// ============================================================
// GYMFREAKS — GymFreaksUI.java
// Java conversion of all JavaScript logic from index.html
// Covers: Exercise DB, Muscle Meta, Schedule/Splits,
//         Personal Bests, Health Calculator, Rest Timer,
//         Day Selection, Workout Rendering, Section Nav
// ============================================================
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.*;

// ─────────────────────────────────────────────────────────────
// ExerciseEntry.java
// Mirrors the JS exercise objects in EX{} — each muscle group
// ─────────────────────────────────────────────────────────────
class ExerciseEntry {

    public static class Mistake {
        public final String title;
        public final String description;
        public Mistake(String title, String description) {
            this.title = title;
            this.description = description;
        }
        @Override public String toString() {
            return title + ": " + description;
        }
    }

    public final int             id;
    public final String          name;
    public final String          tag;
    public final String          category;      // "Compound" | "Isolation" | "Bodyweight"
    public final String          videoPath;
    public final String          youtubeId;     // YouTube video ID (yt field)
    public final String          sets;
    public final double          defaultWeight; // kg
    public final List<String>    primaryMuscles;
    public final List<String>    secondaryMuscles;
    public final List<String>    formCues;
    public final List<Mistake>   mistakes;

    public ExerciseEntry(int id, String name, String tag, String category,
                         String videoPath, String youtubeId, String sets, double defaultWeight,
                         List<String> primary, List<String> secondary,
                         List<String> cues, List<Mistake> mistakes) {
        this.id               = id;
        this.name             = name;
        this.tag              = tag;
        this.category         = category;
        this.videoPath        = videoPath;
        this.youtubeId        = youtubeId;
        this.sets             = sets;
        this.defaultWeight    = defaultWeight;
        this.primaryMuscles   = Collections.unmodifiableList(primary);
        this.secondaryMuscles = Collections.unmodifiableList(secondary);
        this.formCues         = Collections.unmodifiableList(cues);
        this.mistakes         = Collections.unmodifiableList(mistakes);
    }

    public String getFirstCue() {
        return formCues.isEmpty() ? "" : formCues.get(0);
    }

    public String getYoutubeThumbnailUrl() {
        return youtubeId != null && !youtubeId.isEmpty()
            ? "https://img.youtube.com/vi/" + youtubeId + "/hqdefault.jpg"
            : "";
    }

    @Override
    public String toString() {
        return String.format("ExerciseEntry{id=%d, name='%s', tag='%s', sets='%s', dw=%.1fkg}",
            id, name, tag, sets, defaultWeight);
    }
}


// ─────────────────────────────────────────────────────────────
// MuscleMeta.java
// Mirrors JS MUSCLE_META{} — label, subtitle, icon key,
// and the SVG element IDs used to highlight the body map
// ─────────────────────────────────────────────────────────────
class MuscleMeta {

    public final String       key;    // e.g. "chest", "front-delt"
    public final String       label;  // e.g. "CHEST", "FRONT DELT"
    public final String       sub;    // e.g. "Pectoralis Major & Minor"
    public final String       icon;   // "chest"|"delt"|"back"|"arm"|"leg"|"core"
    public final List<String> svgIds; // HTML element IDs to light up on hover

    public MuscleMeta(String key, String label, String sub, String icon, List<String> svgIds) {
        this.key    = key;
        this.label  = label;
        this.sub    = sub;
        this.icon   = icon;
        this.svgIds = Collections.unmodifiableList(svgIds);
    }

    @Override
    public String toString() {
        return String.format("MuscleMeta{key='%s', label='%s', svgIds=%s}", key, label, svgIds);
    }
}


// ─────────────────────────────────────────────────────────────
// ExerciseDatabase.java
// Java equivalent of JS const EX={...} and MUSCLE_META
// Complete exercise library — all 34 exercises across 12 groups
// ─────────────────────────────────────────────────────────────
class ExerciseDatabase {

    // All exercises keyed by muscle group (mirrors JS EX object)
    private final Map<String, List<ExerciseEntry>> exerciseMap = new LinkedHashMap<>();

    // Muscle metadata (mirrors JS MUSCLE_META)
    private final Map<String, MuscleMeta> muscleMetaMap = new LinkedHashMap<>();

    // ── Convenience builder helpers ──────────────────────────
    private static ExerciseEntry.Mistake m(String t, String d) {
        return new ExerciseEntry.Mistake(t, d);
    }

    private static <T> List<T> l(T... items) {
        return new ArrayList<>(Arrays.asList(items));
    }

    public ExerciseDatabase() {
        buildExercises();
        buildMuscleMeta();
    }

    // ── Exercise Library (JS EX{} converted) ─────────────────
    private void buildExercises() {

        // CHEST
        put("chest", new ExerciseEntry(1, "Barbell Bench Press", "CHEST", "Compound",
            "/videos/bench_press.mp4", "vcBig73ojpE", "4×8", 80,
            l("chest"), l("front-delt", "tricep"),
            l("Retract scapula, arch back naturally",
              "Grip just outside shoulder width",
              "Bar to lower chest, press to lockout",
              "Drive feet into floor throughout"),
            l(m("Bouncing bar", "Removes tension, risks sternum"),
              m("Elbows at 90°", "Shoulder impingement risk"),
              m("Butt off bench", "Reduces stability and power"))));

        put("chest", new ExerciseEntry(2, "Incline DB Press", "UPPER CHEST", "Compound",
            "/videos/incline_db_press.mp4", "8iPEnn-ltC8", "4×10", 30,
            l("chest"), l("front-delt", "tricep"),
            l("30–45° bench only", "Full stretch at bottom",
              "Squeeze hard at top", "Elbows at 45° to torso"),
            l(m("Bench too steep", "Becomes a shoulder press"),
              m("Half reps", "Misses pec stretch"),
              m("Bar not touching chest", "Reduced ROM"))));

        put("chest", new ExerciseEntry(3, "Cable Fly", "CHEST", "Isolation",
            "/videos/cable_fly.mp4", "Iwe6AmxVf7o", "3×15", 15,
            l("chest"), l("front-delt"),
            l("Slight bend in elbows", "Arc motion — hug a barrel",
              "Squeeze at crossover point", "Full stretch at end range"),
            l(m("Pressing not flying", "Triceps take over"),
              m("Letting cables snap back", "Loses eccentric tension"))));

        put("chest", new ExerciseEntry(4, "Chest Dips", "LOWER CHEST", "Compound",
            "/videos/chest_dips.mp4", "2z8JmcrW-As", "3×12", 0,
            l("chest"), l("tricep", "front-delt"),
            l("Lean forward 30° for chest", "Full depth — stretch pec at bottom",
              "Control the descent", "Lock out at top"),
            l(m("Staying upright", "Works triceps not chest"),
              m("Partial reps", "No lower chest stretch"))));

        put("chest", new ExerciseEntry(5, "DB Pullover", "CHEST/LATS", "Isolation",
            "/videos/db_pullover.mp4", "Qc4L9I3pHnw", "3×12", 20,
            l("chest"), l("lats"),
            l("Arms nearly straight throughout", "Stretch fully behind head",
              "Bring to hips not chest", "Keep hips low on bench"),
            l(m("Bending elbows too much", "Removes chest stretch"),
              m("Going too fast", "Loses the eccentric benefit"))));

        put("chest", new ExerciseEntry(6, "Push-ups", "CHEST", "Bodyweight",
            "/videos/pushups.mp4", "IODxDxX7oi4", "4×20", 0,
            l("chest"), l("tricep", "front-delt"),
            l("Hands slightly wider than shoulders", "Full depression at bottom",
              "Squeeze chest at top", "Core rigid throughout"),
            l(m("Sagging hips", "Lower back compression"),
              m("Partial range", "Reduced muscle activation"))));

        // FRONT DELT
        put("front-delt", new ExerciseEntry(7, "Overhead Press", "FRONT DELT", "Compound",
            "/videos/ohp.mp4", "2yjwXTZQDDI", "4×6", 60,
            l("front-delt", "side-delt"), l("tricep", "traps"),
            l("Core braced hard", "Bar over mid-foot",
              "Press straight overhead", "Full lockout — shrug at top"),
            l(m("Bar drifting forward", "Loses line of force"),
              m("Hyperextending back", "Lumbar compression risk"))));

        put("front-delt", new ExerciseEntry(8, "Arnold Press", "FRONT DELT", "Compound",
            "/videos/arnold_press.mp4", "6Z15_WdXmVw", "3×12", 20,
            l("front-delt"), l("side-delt", "tricep"),
            l("Rotate as you press up", "Full external rotation at bottom",
              "Controlled tempo on the way down", "Don't lose the rotation pattern"),
            l(m("Rushing rotation", "Loses the full delt sweep"),
              m("Too heavy", "Form breaks immediately"))));

        put("front-delt", new ExerciseEntry(9, "Front Raise", "FRONT DELT", "Isolation",
            "/videos/front_raise.mp4", "Ofo2DQdT7DA", "3×15", 10,
            l("front-delt"), l("traps"),
            l("Raise to eye level only", "Pronated or neutral grip",
              "Slow 3-second negative", "No body swing"),
            l(m("Going above shoulder", "Impingement risk"),
              m("Using momentum", "Removes delt tension"))));

        // SIDE DELT
        put("side-delt", new ExerciseEntry(10, "Lateral Raises", "SIDE DELT", "Isolation",
            "/videos/lateral_raise.mp4", "kDqklk1ZESo", "4×15", 12,
            l("side-delt"), l("traps"),
            l("Lead with elbows not hands", "Slight internal rotation — pinky up",
              "Stop at shoulder height", "3-second negative"),
            l(m("Going too heavy", "Traps dominate"),
              m("Raising too high", "Impingement zone above shoulder"))));

        put("side-delt", new ExerciseEntry(11, "Cable Lateral", "SIDE DELT", "Isolation",
            "/videos/cable_lateral.mp4", "gjXX8g-VPXI", "3×20", 8,
            l("side-delt"), l(),
            l("Cross-body cable for constant tension", "Lead with elbow throughout",
              "Don't shrug at top", "Pause 1 second at peak"),
            l(m("Arm straight", "Loses delt-specific ROM"),
              m("Leaning into cable", "Removes resistance from side delt"))));

        // REAR DELT
        put("rear-delt", new ExerciseEntry(12, "Face Pulls", "REAR DELT", "Isolation",
            "/videos/face_pulls.mp4", "eIq5CB9JfKE", "4×20", 20,
            l("rear-delt"), l("traps"),
            l("Pull to face level", "External rotate — double bicep at end",
              "Elbows above the rope", "Light weight, high reps"),
            l(m("Too heavy", "Traps dominate completely"),
              m("Pulling to neck", "Wrong angle, no rear delt work"))));

        put("rear-delt", new ExerciseEntry(13, "Reverse Fly", "REAR DELT", "Isolation",
            "/videos/reverse_fly.mp4", "ttvfGg9d76c", "3×15", 10,
            l("rear-delt"), l("traps"),
            l("Hinge 45° at hips", "Lead with elbows wide",
              "Squeeze rear delts at top", "Controlled full descent"),
            l(m("Using too much body sway", "Back takes over"),
              m("Elbows dropping", "Turns into a row"))));

        // LATS
        put("lats", new ExerciseEntry(14, "Pull-ups Weighted", "LATS", "Compound",
            "/videos/pullups.mp4", "eGo4IYlbE5g", "4×8", 0,
            l("lats"), l("bicep", "rear-delt"),
            l("Dead hang to start", "Drive elbows down and back",
              "Chin above bar at top", "Full extension every rep"),
            l(m("Kipping", "Momentum removes lat work"),
              m("Short ROM", "Lats never stretch fully"))));

        put("lats", new ExerciseEntry(15, "Barbell Row", "BACK", "Compound",
            "/videos/bb_row.mp4", "G8l_8chR5BE", "4×8", 80,
            l("lats", "rear-delt"), l("bicep", "traps"),
            l("45° torso or parallel", "Pull to lower sternum",
              "Squeeze shoulder blades hard", "Full stretch at bottom"),
            l(m("Torso bouncing", "Back becomes a lever"),
              m("Too upright", "Becomes a shrug not row"))));

        put("lats", new ExerciseEntry(16, "Lat Pulldown", "LATS", "Compound",
            "/videos/lat_pulldown.mp4", "CAwf7n6Luuc", "4×10", 70,
            l("lats"), l("bicep"),
            l("Wide overhand grip", "Lean slightly back",
              "Pull to upper chest", "Full stretch at top"),
            l(m("Behind the neck", "Cervical spine injury risk"),
              m("Using arms only", "Not engaging the lats"),
              m("Short ROM", "Lats don't fully contract"))));

        // TRAPS
        put("traps", new ExerciseEntry(17, "Barbell Shrug", "TRAPS", "Isolation",
            "/videos/shrugs.mp4", "cJRVVxmytaM", "4×12", 100,
            l("traps"), l(),
            l("Full elevation at top", "Pause 1 second — squeeze",
              "Don't roll shoulders", "Controlled descent"),
            l(m("Rolling shoulders", "AC joint wear"),
              m("Partial range", "Traps need full ROM"))));

        put("traps", new ExerciseEntry(18, "Deadlift", "BACK/TRAPS", "Compound",
            "/videos/deadlift.mp4", "op9kVnSso6Q", "4×5", 140,
            l("lats", "traps"), l("hamstrings", "quads"),
            l("Bar over mid-foot", "Lats tight — protect armpits",
              "Push floor away", "Lock out glutes hard at top"),
            l(m("Rounding lower back", "Catastrophic injury risk"),
              m("Bar drifting forward", "Creates dangerous lever"))));

        // BICEPS
        put("bicep", new ExerciseEntry(19, "Barbell Curl", "BICEPS", "Isolation",
            "/videos/bb_curl.mp4", "kwG2ipFRgfo", "4×10", 40,
            l("bicep"), l(),
            l("Elbows pinned to sides", "Full extension at bottom",
              "Supinate at top", "3-second negative"),
            l(m("Swinging body", "Turns into hip thrust"),
              m("Partial reps", "Short head gets no work"))));

        put("bicep", new ExerciseEntry(20, "Hammer Curls", "BRACHIALIS", "Isolation",
            "/videos/hammer_curl.mp4", "zC3nLlEvin4", "3×12", 20,
            l("bicep"), l(),
            l("Neutral grip throughout", "No body swing",
              "Squeeze at top", "Slow controlled descent"),
            l(m("Rotating to regular curl", "Loses brachialis advantage"),
              m("Too fast", "Momentum negates isolation"))));

        put("bicep", new ExerciseEntry(21, "Incline DB Curl", "LONG HEAD", "Isolation",
            "/videos/incline_curl.mp4", "soxrZlIl35U", "3×12", 14,
            l("bicep"), l(),
            l("Fully extended hang position", "Maximizes long head stretch",
              "Slow controlled rep", "Don't swing elbows forward"),
            l(m("Elbow drifting forward", "Loses long head stretch"),
              m("Heavy weight", "Form collapses immediately"))));

        // TRICEPS
        put("tricep", new ExerciseEntry(22, "Tricep Pushdowns", "TRICEPS", "Isolation",
            "/videos/tricep_pushdowns.mp4", "vB5OHsJ3EME", "3×12", 40,
            l("tricep"), l(),
            l("Elbows locked at sides", "Full lockout at bottom",
              "Squeeze 1 second", "3-second return"),
            l(m("Elbows flaring", "Chest takes over"),
              m("Partial reps", "Long head not stretched"))));

        put("tricep", new ExerciseEntry(23, "Skull Crushers", "TRICEPS", "Isolation",
            "/videos/skull_crushers.mp4", "d_KZxkY_0cM", "3×10", 30,
            l("tricep"), l(),
            l("Bar to forehead — control!", "Upper arms vertical throughout",
              "Full extension at top", "Don't flare elbows out"),
            l(m("Moving upper arms", "Becomes a partial press"),
              m("Bouncing at bottom", "Elbow joint stress"))));

        put("tricep", new ExerciseEntry(24, "Close Grip Bench", "TRICEPS", "Compound",
            "/videos/close_grip.mp4", "nEF0bv2FW94", "4×8", 70,
            l("tricep"), l("chest", "front-delt"),
            l("Grip shoulder width — not closer", "Elbows at 45-60°",
              "Full stretch at bottom", "Lockout at top"),
            l(m("Grip too narrow", "Wrist strain, ulnar nerve"),
              m("Elbows flaring wide", "Chest dominates movement"))));

        // QUADS
        put("quads", new ExerciseEntry(25, "Barbell Squat", "QUADS", "Compound",
            "/videos/squat.mp4", "ultWZbUMPL8", "5×5", 120,
            l("quads"), l("hamstrings", "calves"),
            l("Hip-width stance, toes 30°", "Break hips and knees together",
              "Crease of hip below knee at depth", "Drive knees out throughout"),
            l(m("Good morning squat", "Hips rise first — spine loads"),
              m("Knee cave", "Medial knee collapse — injury"),
              m("Quarter squats", "Half the muscle, all the ego"))));

        put("quads", new ExerciseEntry(26, "Leg Press", "QUADS", "Compound",
            "/videos/leg_press.mp4", "IZxyjW7MPJQ", "4×12", 160,
            l("quads"), l("hamstrings"),
            l("Feet shoulder width, mid-platform", "Don't lock knees out",
              "Thighs touch chest at depth", "Lower back stays on pad"),
            l(m("Knees caving", "Track over toes always"),
              m("Partial reps heavy", "Ego — no muscle stimulus"),
              m("Lumbar rounding", "Disc injury risk"))));

        put("quads", new ExerciseEntry(27, "Leg Extension", "QUADS", "Isolation",
            "/videos/leg_extension.mp4", "YyvSfVjQeL0", "3×15", 50,
            l("quads"), l(),
            l("Full extension at top", "Pause and squeeze hard",
              "Slow 3-second negative", "Don't use momentum"),
            l(m("Partial reps", "VMO never activates fully"),
              m("Too heavy", "Knee cap stress at heavy weight"))));

        // HAMSTRINGS
        put("hamstrings", new ExerciseEntry(28, "Romanian Deadlift", "HAMSTRINGS", "Compound",
            "/videos/rdl.mp4", "JCXUYuzwNrM", "4×10", 80,
            l("hamstrings"), l("lats", "traps"),
            l("Micro-bend in knees locked", "Hinge from hips — push back",
              "Bar drags down thighs", "Drive hips forward to stand"),
            l(m("Bending knees too much", "Becomes a deadlift not RDL"),
              m("Bar away from body", "Dangerous back lever"))));

        put("hamstrings", new ExerciseEntry(29, "Leg Curl", "HAMSTRINGS", "Isolation",
            "/videos/leg_curl.mp4", "1Tq3QdYUuHs", "3×15", 50,
            l("hamstrings"), l(),
            l("Hips flat throughout", "Full range — near extension to full curl",
              "Squeeze hard at top", "3-second eccentric"),
            l(m("Lifting hips", "Glutes assist, hams get less"),
              m("Momentum", "Eccentric tension lost"))));

        put("hamstrings", new ExerciseEntry(30, "Hip Thrust", "GLUTES/HAMS", "Compound",
            "/videos/hip_thrust.mp4", "xDmFkJxPzeM", "4×12", 80,
            l("hamstrings"), l("quads"),
            l("Bench at shoulder blade height", "Drive through heels",
              "Full hip extension at top", "Posterior pelvic tilt at top"),
            l(m("Hyperextending lumbar", "Back takes over from glutes"),
              m("Not reaching full extension", "Glutes never fully contract"))));

        // CALVES
        put("calves", new ExerciseEntry(31, "Standing Calf Raise", "CALVES", "Isolation",
            "/videos/calf_raise.mp4", "gwLzBJYoWlI", "5×20", 60,
            l("calves"), l(),
            l("Deep stretch at bottom", "Full plantarflexion at top",
              "Pause 1 second — squeeze", "Straight leg = gastrocnemius"),
            l(m("Short range of motion", "No stretch — no growth"),
              m("Bouncing at bottom", "Achilles tendon risk"))));

        put("calves", new ExerciseEntry(32, "Seated Calf Raise", "SOLEUS", "Isolation",
            "/videos/seated_calf.mp4", "JbyjNymZOt0", "4×20", 40,
            l("calves"), l(),
            l("Bent knee targets soleus", "Deep stretch at bottom",
              "Controlled rep tempo", "Heels fully lowered each rep"),
            l(m("Locked knee", "Gastrocnemius takes over"),
              m("Partial range", "Soleus gets no benefit"))));

        // ABS
        put("abs", new ExerciseEntry(33, "Cable Crunch", "ABS", "Isolation",
            "/videos/cable_crunch.mp4", "2fbujeH3F0E", "4×15", 30,
            l("abs"), l(),
            l("Kneel, pull with abs not arms", "Round spine toward knees",
              "Hold contraction 1 second", "Don't pull with neck"),
            l(m("Hip flexors dominating", "Abs get no direct work"),
              m("Using arms to pull", "Shoulder and lat work instead"))));

        put("abs", new ExerciseEntry(34, "Hanging Leg Raise", "LOWER ABS", "Compound",
            "/videos/leg_raise.mp4", "hdng3Nm1x_E", "3×15", 0,
            l("abs"), l(),
            l("Full dead hang start", "Legs together, controlled raise",
              "Posterior pelvic tilt at top", "Slow controlled return"),
            l(m("Swinging", "Momentum removes abs from lift"),
              m("Bent knees", "Hip flexors dominate"))));
    }

    private void put(String group, ExerciseEntry ex) {
        exerciseMap.computeIfAbsent(group, k -> new ArrayList<>()).add(ex);
    }

    // ── Muscle Meta (JS MUSCLE_META converted) ───────────────
    private void buildMuscleMeta() {
        addMeta("chest",       "CHEST",       "Pectoralis Major & Minor",   "chest",
                l("mms-chest"));
        addMeta("front-delt",  "FRONT DELT",  "Anterior Deltoid",           "delt",
                l("mms-fdelt-l","mms-fdelt-r"));
        addMeta("side-delt",   "SIDE DELT",   "Medial Deltoid",             "delt",
                l("mms-sdelt-l","mms-sdelt-r"));
        addMeta("rear-delt",   "REAR DELT",   "Posterior Deltoid",          "delt",
                l("mms-fdelt-l","mms-fdelt-r"));
        addMeta("lats",        "LATS",        "Latissimus Dorsi",            "back",
                l("mms-lat-l","mms-lat-r"));
        addMeta("traps",       "TRAPS",       "Trapezius",                   "back",
                l("mms-traps"));
        addMeta("bicep",       "BICEPS",      "Biceps Brachii",              "arm",
                l("mms-bicep-l","mms-bicep-r"));
        addMeta("tricep",      "TRICEPS",     "Triceps Brachii",             "arm",
                l("mms-tricep-l","mms-tricep-r"));
        addMeta("quads",       "QUADS",       "Quadriceps Femoris",          "leg",
                l("mms-quad-l","mms-quad-r"));
        addMeta("hamstrings",  "HAMSTRINGS",  "Biceps Femoris",              "leg",
                l("mms-ham-l","mms-ham-r"));
        addMeta("calves",      "CALVES",      "Gastrocnemius & Soleus",      "leg",
                l("mms-calf-l","mms-calf-r"));
        addMeta("abs",         "ABS / CORE",  "Rectus Abdominis",            "core",
                l("mms-abs-1","mms-abs-2","mms-abs-3","mms-abs-4"));
    }

    private void addMeta(String key, String label, String sub, String icon, List<String> svgIds) {
        muscleMetaMap.put(key, new MuscleMeta(key, label, sub, icon, svgIds));
    }

    // ── Public accessors ──────────────────────────────────────

    /** All exercises for a given muscle group key */
    public List<ExerciseEntry> getByMuscle(String muscleKey) {
        return exerciseMap.getOrDefault(muscleKey, Collections.emptyList());
    }

    /** Find a single exercise by numeric ID */
    public Optional<ExerciseEntry> getById(int id) {
        return exerciseMap.values().stream()
            .flatMap(Collection::stream)
            .filter(e -> e.id == id)
            .findFirst();
    }

    /** All muscle group keys in display order */
    public Set<String> getMuscleKeys() {
        return Collections.unmodifiableSet(exerciseMap.keySet());
    }

    public MuscleMeta getMuscleMeta(String key) {
        return muscleMetaMap.get(key);
    }

    public Map<String, MuscleMeta> getAllMuscleMeta() {
        return Collections.unmodifiableMap(muscleMetaMap);
    }

    /** Total exercise count across all groups */
    public int totalExercises() {
        return exerciseMap.values().stream().mapToInt(List::size).sum();
    }
}


// ─────────────────────────────────────────────────────────────
// WorkoutSplit.java
// Mirrors JS SPLITS{} — named training splits with per-day types
// ─────────────────────────────────────────────────────────────
class WorkoutSplit {

    public static final String[] DAYS_SHORT = {"MON","TUE","WED","THU","FRI","SAT","SUN"};

    public static final String[] WORKOUT_OPTIONS = {
        "PUSH","PULL","LEGS","CHEST","BACK","SHOULDERS","ARMS",
        "UPPER","LOWER","FULL BODY","ABS","CARDIO","REST"
    };

    public final String   key;
    public final String   name;
    public final String   description;
    public final String[] days;    // 7 entries Mon-Sun
    public final String[] muscles; // 7 entries Mon-Sun

    public WorkoutSplit(String key, String name, String description,
                        String[] days, String[] muscles) {
        this.key         = key;
        this.name        = name;
        this.description = description;
        this.days        = days.clone();
        this.muscles     = muscles.clone();
    }

    public String getDayType(int dayIndex) {
        return (dayIndex >= 0 && dayIndex < days.length) ? days[dayIndex] : "—";
    }

    public String getDayMuscles(int dayIndex) {
        return (dayIndex >= 0 && dayIndex < muscles.length) ? muscles[dayIndex] : "";
    }

    @Override public String toString() {
        return "WorkoutSplit{key='" + key + "', name='" + name + "'}";
    }

    // ── Factory: all built-in splits (JS SPLITS{} converted) ─
    public static Map<String, WorkoutSplit> getBuiltInSplits() {
        Map<String, WorkoutSplit> map = new LinkedHashMap<>();

        map.put("ppl", new WorkoutSplit("ppl",
            "PPL (Push Pull Legs)",
            "Push/Pull/Legs — The gold standard for intermediate athletes. Max frequency + recovery.",
            new String[]{"PUSH DAY","PULL DAY","LEG DAY","PUSH DAY","PULL DAY","LEG DAY","REST"},
            new String[]{"Chest·Shoulders·Triceps","Back·Biceps·Rear Delts",
                         "Quads·Hams·Glutes·Calves","Chest·Shoulders·Triceps",
                         "Back·Biceps·Rear Delts","Quads·Hams·Glutes·Calves","Active Recovery"}));

        map.put("upper_lower", new WorkoutSplit("upper_lower",
            "Upper / Lower",
            "Upper/Lower split — 4 days. Ideal for beginners and intermediate lifters. Simple, effective, proven.",
            new String[]{"UPPER","LOWER","REST","UPPER","LOWER","REST","REST"},
            new String[]{"Chest·Back·Shoulders·Arms","Quads·Hams·Glutes·Calves",
                         "Rest","Chest·Back·Shoulders·Arms","Quads·Hams·Glutes·Calves",
                         "Rest","Rest"}));

        map.put("bro", new WorkoutSplit("bro",
            "Bro Split (Classic)",
            "Classic bodybuilder split. Each muscle once per week with full focus and high volume.",
            new String[]{"CHEST","BACK","SHOULDERS","ARMS","LEGS","ABS/CORE","REST"},
            new String[]{"Pecs · All Angles","Lats · Traps · Rhomboids",
                         "Front·Side·Rear Delt","Biceps · Triceps",
                         "Quads · Hams · Calves","Core · Cardio","Recovery"}));

        map.put("fullbody", new WorkoutSplit("fullbody",
            "Full Body (3x/week)",
            "Full body training 3 days per week. Best for beginners. Maximum frequency per muscle.",
            new String[]{"FULL BODY","REST","FULL BODY","REST","FULL BODY","REST","REST"},
            new String[]{"All major groups","Rest","All major groups",
                         "Rest","All major groups","Rest","Rest"}));

        map.put("arnolds", new WorkoutSplit("arnolds",
            "Arnold's Split",
            "Arnold's legendary 6-day split. Volume king. For advanced athletes who can handle the workload.",
            new String[]{"CHEST/BACK","SHOULDERS/ARMS","LEGS/ABS",
                         "CHEST/BACK","SHOULDERS/ARMS","LEGS/ABS","REST"},
            new String[]{"Chest + Back superset","Shoulders + Biceps + Triceps",
                         "Quads·Hams·Glutes·Abs","Chest + Back superset",
                         "Shoulders + Biceps + Triceps","Quads·Hams·Glutes·Abs","Recovery"}));

        // Custom split starts empty
        map.put("custom", new WorkoutSplit("custom",
            "Custom Split ⚙",
            "Build your own split. Define each day below. Save and apply it instantly.",
            new String[]{"","","","","","",""},
            new String[]{"","","","","","",""}));

        return map;
    }
}


// ─────────────────────────────────────────────────────────────
// DaySchedule.java
// Mirrors JS SCHEDULE_DEF[] — static workout schedule per day
// Also controls which exercises appear on each day (DAY_EX_KEYS)
// ─────────────────────────────────────────────────────────────
class DaySchedule {

    public final int    dayIndex;   // 0=Mon … 6=Sun
    public final String day;        // "MONDAY" etc
    public final String type;       // "PUSH DAY" etc
    public final String muscles;
    public final String intensity;  // "HIGH" | "EXTREME" | "RECOVERY"
    public final int    exCount;
    public final int    durationMin;

    public DaySchedule(int dayIndex, String day, String type, String muscles,
                       String intensity, int exCount, int durationMin) {
        this.dayIndex     = dayIndex;
        this.day          = day;
        this.type         = type;
        this.muscles      = muscles;
        this.intensity    = intensity;
        this.exCount      = exCount;
        this.durationMin  = durationMin;
    }

    public boolean isRestDay() { return exCount == 0; }

    @Override public String toString() {
        return String.format("DaySchedule{%s — %s (%s)}", day, type, intensity);
    }

    // ── Static schedule definition (JS SCHEDULE_DEF converted) ─
    public static final List<DaySchedule> WEEK = Arrays.asList(
        new DaySchedule(0, "MONDAY",    "PUSH DAY", "Chest · Shoulders · Triceps",     "HIGH",     6, 75),
        new DaySchedule(1, "TUESDAY",   "PULL DAY", "Back · Biceps · Rear Delts",       "HIGH",     6, 70),
        new DaySchedule(2, "WEDNESDAY", "LEG DAY",  "Quads · Hams · Glutes · Calves",   "EXTREME",  6, 85),
        new DaySchedule(3, "THURSDAY",  "PUSH DAY", "Chest · Shoulders · Triceps",      "HIGH",     6, 70),
        new DaySchedule(4, "FRIDAY",    "PULL DAY", "Back · Biceps · Rear Delts",        "HIGH",     6, 70),
        new DaySchedule(5, "SATURDAY",  "LEG DAY",  "Quads · Hams · Glutes · Calves",   "HIGH",     6, 80),
        new DaySchedule(6, "SUNDAY",    "REST DAY", "Active Recovery · Mobility",        "RECOVERY", 0, 0)
    );

    public static DaySchedule forIndex(int dayIndex) {
        return WEEK.get(Math.max(0, Math.min(6, dayIndex)));
    }

    /** Equivalent of JS (new Date().getDay()+6)%7 — Mon=0, Sun=6 */
    public static int todayIndex() {
        return (LocalDate.now().getDayOfWeek().getValue() - 1); // Mon=0 ... Sun=6
    }
}


// ─────────────────────────────────────────────────────────────
// WorkoutDayBuilder.java
// Mirrors JS DAY_EX_KEYS[] — builds the exercise list per day
// ─────────────────────────────────────────────────────────────
class WorkoutDayBuilder {

    private final ExerciseDatabase db;

    public WorkoutDayBuilder(ExerciseDatabase db) {
        this.db = db;
    }

    /**
     * Returns the exercise list for a given day index (0=Mon … 6=Sun).
     * Mirrors the JS DAY_EX_KEYS array construction.
     */
    public List<ExerciseEntry> getExercisesForDay(int dayIndex) {
        List<ExerciseEntry> chest    = db.getByMuscle("chest");
        List<ExerciseEntry> fDelt    = db.getByMuscle("front-delt");
        List<ExerciseEntry> sDelt    = db.getByMuscle("side-delt");
        List<ExerciseEntry> tricep   = db.getByMuscle("tricep");
        List<ExerciseEntry> lats     = db.getByMuscle("lats");
        List<ExerciseEntry> rDelt    = db.getByMuscle("rear-delt");
        List<ExerciseEntry> bicep    = db.getByMuscle("bicep");
        List<ExerciseEntry> traps    = db.getByMuscle("traps");
        List<ExerciseEntry> quads    = db.getByMuscle("quads");
        List<ExerciseEntry> hams     = db.getByMuscle("hamstrings");
        List<ExerciseEntry> calves   = db.getByMuscle("calves");

        switch (dayIndex) {
            case 0: // Monday — Push A
                return concat(slice(chest, 0, 2), slice(fDelt, 0, 2), slice(tricep, 0, 2));
            case 1: // Tuesday — Pull A
                return concat(slice(lats, 0, 2), slice(rDelt, 0, 1), slice(bicep, 0, 2), slice(traps, 0, 1));
            case 2: // Wednesday — Legs A
                return concat(slice(quads, 0, 2), slice(hams, 0, 2), calves);
            case 3: // Thursday — Push B
                return concat(slice(chest, 1, 3), slice(sDelt, 0, 2), slice(tricep, 1, 3));
            case 4: // Friday — Pull B
                return concat(slice(lats, 1, 3), slice(rDelt, 1, 2), slice(bicep, 1, 3));
            case 5: // Saturday — Legs B
                return concat(slice(quads, 1, 3), slice(hams, 1, 3), calves);
            case 6: // Sunday — Rest
            default:
                return Collections.emptyList();
        }
    }

    private static List<ExerciseEntry> slice(List<ExerciseEntry> src, int from, int to) {
        if (src == null || src.isEmpty()) return Collections.emptyList();
        int end = Math.min(to, src.size());
        int start = Math.min(from, end);
        return new ArrayList<>(src.subList(start, end));
    }

    @SafeVarargs
    private static List<ExerciseEntry> concat(List<ExerciseEntry>... lists) {
        List<ExerciseEntry> result = new ArrayList<>();
        for (List<ExerciseEntry> list : lists) result.addAll(list);
        return result;
    }
}


// ─────────────────────────────────────────────────────────────
// PersonalBestTracker.java  (enhanced from Exercise.java version)
// Mirrors JS PB{}, getPB(), logPBData(), and the Hall of Fame
// ─────────────────────────────────────────────────────────────
class PersonalBestTracker {

    public static class PersonalBest {
        public final String        exerciseName;
        public final double        weightKg;
        public final int           reps;
        public final LocalDateTime achievedAt;

        PersonalBest(String name, double w, int r) {
            this.exerciseName = name;
            this.weightKg     = w;
            this.reps         = r;
            this.achievedAt   = LocalDateTime.now();
        }

        /** Short date string — mirrors JS new Date().toLocaleDateString('en',{month:'short',day:'numeric'}) */
        public String getFormattedDate() {
            return achievedAt.format(DateTimeFormatter.ofPattern("MMM d"));
        }

        @Override public String toString() {
            return String.format("PB{%s — %.1f kg × %d  (%s)}", exerciseName, weightKg, reps, getFormattedDate());
        }
    }

    public static class LogResult {
        public final boolean isNewPB;
        public final Double  prevWeight; // null if first ever entry
        LogResult(boolean isNew, Double prev) { this.isNewPB = isNew; this.prevWeight = prev; }
    }

    private final Map<String, PersonalBest>    bests   = new LinkedHashMap<>();
    private final List<Map<String, Object>>    allLogs = new ArrayList<>();

    /** Mirrors JS logPBData(n, w, r) */
    public LogResult logSet(String exerciseName, double weightKg, int reps) {
        PersonalBest existing = bests.get(exerciseName);
        boolean isNew = (existing == null || weightKg > existing.weightKg);
        Double prev   = existing != null ? existing.weightKg : null;

        if (isNew) bests.put(exerciseName, new PersonalBest(exerciseName, weightKg, reps));

        Map<String, Object> log = new LinkedHashMap<>();
        log.put("exercise",  exerciseName);
        log.put("weight",    weightKg);
        log.put("reps",      reps);
        log.put("volume",    weightKg * reps);
        log.put("timestamp", LocalDateTime.now().toString());
        allLogs.add(log);

        return new LogResult(isNew, prev);
    }

    /** Mirrors JS getPB(n) */
    public Optional<PersonalBest> getPB(String exerciseName) {
        return Optional.ofNullable(bests.get(exerciseName));
    }

    /** Hall of Fame — sorted by weight DESC (mirrors JS getHallOfFame()) */
    public List<PersonalBest> getHallOfFame() {
        return bests.values().stream()
            .sorted(Comparator.comparingDouble((PersonalBest pb) -> pb.weightKg).reversed())
            .collect(Collectors.toList());
    }

    /** Today's logs only */
    public List<Map<String, Object>> getTodayLogs() {
        String today = LocalDate.now().toString();
        return allLogs.stream()
            .filter(l -> l.get("timestamp").toString().startsWith(today))
            .collect(Collectors.toList());
    }
}


// ─────────────────────────────────────────────────────────────
// HealthCalculator.java  (mirrors JS calcH() function)
// BMI, BMR (Mifflin-St Jeor male), TDEE, Calorie Goal
// ─────────────────────────────────────────────────────────────
class HealthCalculator {

    public enum ActivityLevel {
        SEDENTARY(1.2),
        LIGHT(1.375),
        MODERATE(1.55),
        VERY_ACTIVE(1.725),
        ATHLETE(1.9);

        public final double factor;
        ActivityLevel(double f) { this.factor = f; }

        /** Map JS select value (e.g. "1.55") to enum */
        public static ActivityLevel fromFactor(double f) {
            for (ActivityLevel a : values())
                if (Math.abs(a.factor - f) < 0.001) return a;
            return MODERATE;
        }
    }

    public enum Goal { CUT, MAINTAIN, BULK }

    public static class HealthProfile {
        public final double bmi;
        public final String bmiCategory;  // "UNDERWEIGHT" | "NORMAL" | "OVERWEIGHT" | "OBESE"
        public final int    bmr;
        public final int    tdee;
        public final int    calorieGoal;
        public final Goal   goal;

        HealthProfile(double bmi, String cat, int bmr, int tdee, int goal, Goal goalMode) {
            this.bmi          = bmi;
            this.bmiCategory  = cat;
            this.bmr          = bmr;
            this.tdee         = tdee;
            this.calorieGoal  = goal;
            this.goal         = goalMode;
        }

        @Override public String toString() {
            return String.format(
                "HealthProfile{BMI=%.1f (%s), BMR=%d, TDEE=%d, target=%d (%s)}",
                bmi, bmiCategory, bmr, tdee, calorieGoal, goal);
        }
    }

    /** mirrors: const bmi = Math.round((w/((h/100)**2))*10)/10 */
    public static double computeBMI(double weightKg, double heightCm) {
        double hm = heightCm / 100.0;
        return Math.round((weightKg / (hm * hm)) * 10.0) / 10.0;
    }

    /** mirrors: const catL=['UNDERWEIGHT','NORMAL','OVERWEIGHT','OBESE'][catI] */
    public static String getBMICategory(double bmi) {
        if (bmi < 18.5) return "UNDERWEIGHT";
        if (bmi < 25.0) return "NORMAL";
        if (bmi < 30.0) return "OVERWEIGHT";
        return "OBESE";
    }

    /** mirrors: const bmr = Math.round(10*w + 6.25*h - 5*a + 5) */
    public static int computeBMR(double weightKg, double heightCm, int age) {
        return (int) Math.round(10.0 * weightKg + 6.25 * heightCm - 5.0 * age + 5);
    }

    /** mirrors: const tdee = Math.round(bmr * act) */
    public static int computeTDEE(int bmr, ActivityLevel level) {
        return (int) Math.round(bmr * level.factor);
    }

    /** mirrors: const goal = goalMode==='cut' ? tdee-450 : goalMode==='bulk' ? tdee+300 : tdee */
    public static int computeGoalCalories(int tdee, Goal goal) {
        switch (goal) {
            case CUT:      return tdee - 450;
            case BULK:     return tdee + 300;
            case MAINTAIN: default: return tdee;
        }
    }

    /** Full profile — mirrors JS calcH() output block */
    public static HealthProfile calculate(double weightKg, double heightCm, int age,
                                          ActivityLevel level, Goal goal) {
        double bmi   = computeBMI(weightKg, heightCm);
        int    bmr   = computeBMR(weightKg, heightCm, age);
        int    tdee  = computeTDEE(bmr, level);
        int    target = computeGoalCalories(tdee, goal);
        return new HealthProfile(bmi, getBMICategory(bmi), bmr, tdee, target, goal);
    }
}


// ─────────────────────────────────────────────────────────────
// RestTimer.java  (mirrors JS tmrTotal/tmrRemain/tmrRunning)
// Countdown timer — start, pause, reset, getStatus
// ─────────────────────────────────────────────────────────────
class RestTimer {

    public enum State { IDLE, RUNNING, PAUSED, COMPLETE }

    private int   totalSeconds;
    private int   remainingSeconds;
    private State state = State.IDLE;
    private long  startEpochMs;

    public RestTimer(int durationSeconds) {
        this.totalSeconds     = durationSeconds;
        this.remainingSeconds = durationSeconds;
    }

    /** mirrors JS startTmr() */
    public void start() {
        if (remainingSeconds <= 0) remainingSeconds = totalSeconds;
        if (state == State.IDLE || state == State.PAUSED) {
            startEpochMs = System.currentTimeMillis();
            state = State.RUNNING;
        }
    }

    /** mirrors JS stopTmr() (pause) */
    public void pause() {
        if (state == State.RUNNING) { sync(); state = State.PAUSED; }
    }

    /** mirrors JS setTmr(s) */
    public void reset(int seconds) {
        totalSeconds = remainingSeconds = seconds;
        state = State.IDLE;
    }

    private void sync() {
        if (state != State.RUNNING) return;
        long elapsed = System.currentTimeMillis() - startEpochMs;
        remainingSeconds = Math.max(0, totalSeconds - (int)(elapsed / 1000));
        if (remainingSeconds == 0) state = State.COMPLETE;
    }

    /** mirrors JS updateTmrDisplay() — returns "MM:SS" string */
    public String getDisplay() {
        sync();
        return String.format("%02d:%02d", remainingSeconds / 60, remainingSeconds % 60);
    }

    /** mirrors JS drawTmr() — stroke-dashoffset progress (0.0 → 1.0) */
    public double getProgressFraction() {
        sync();
        return totalSeconds > 0 ? (1.0 - (double) remainingSeconds / totalSeconds) : 0.0;
    }

    /** Full status map — matches JS tmrRunning, tmrRemain, tmrTotal */
    public Map<String, Object> getStatus() {
        sync();
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("state",       state.name());
        s.put("remaining",   remainingSeconds);
        s.put("total",       totalSeconds);
        s.put("progressPct", Math.round(getProgressFraction() * 100));
        s.put("display",     getDisplay());
        return s;
    }

    public boolean isComplete() { sync(); return state == State.COMPLETE; }
    public State getState()     { sync(); return state; }
    public int getRemaining()   { sync(); return remainingSeconds; }
}


// ─────────────────────────────────────────────────────────────
// SectionController.java
// Mirrors JS showSection() — tracks which section is active
// "workout" | "exercises" | "schedule" | "stats"
// ─────────────────────────────────────────────────────────────
class SectionController {

    public enum Section {
        WORKOUT, EXERCISES, SCHEDULE, STATS
    }

    private Section currentSection = Section.WORKOUT;

    /** Mirrors JS showSection(name) */
    public void showSection(String name) {
        switch (name.toLowerCase()) {
            case "workout":   currentSection = Section.WORKOUT;   break;
            case "exercises": currentSection = Section.EXERCISES; break;
            case "schedule":  currentSection = Section.SCHEDULE;  break;
            case "stats":     currentSection = Section.STATS;     break;
        }
    }

    public void showSection(Section section) { this.currentSection = section; }

    public Section getCurrentSection() { return currentSection; }

    public boolean isActive(String name) {
        return currentSection.name().equalsIgnoreCase(name);
    }
}


// ─────────────────────────────────────────────────────────────
// GymFreaksSession.java
// Top-level session object — wires everything together.
// Mirrors the global JS state: selectedDay, currentSplit,
// goalMode, pbTracker, timer, etc.
// ─────────────────────────────────────────────────────────────
public class GymFreaksSession {

    // ── Core components ───────────────────────────────────────
    private final ExerciseDatabase   db             = new ExerciseDatabase();
    private final WorkoutDayBuilder  dayBuilder     = new WorkoutDayBuilder(db);
    private final PersonalBestTracker pbTracker     = new PersonalBestTracker();
    private final Map<String, WorkoutSplit> splits  = WorkoutSplit.getBuiltInSplits();
    private final SectionController  sectionCtrl    = new SectionController();
    private final RestTimer          timer          = new RestTimer(120);

    // ── Mutable UI state (mirrors JS globals) ─────────────────
    private int                      selectedDay    = DaySchedule.todayIndex();
    private String                   currentSplit   = "ppl";
    private HealthCalculator.Goal    goalMode       = HealthCalculator.Goal.MAINTAIN;

    // ── selectDay(d) ──────────────────────────────────────────
    /** Mirrors JS selectDay(d) */
    public void selectDay(int dayIndex) {
        this.selectedDay = Math.max(0, Math.min(6, dayIndex));
    }

    public int getSelectedDay() { return selectedDay; }

    public DaySchedule getCurrentDaySchedule() {
        return DaySchedule.forIndex(selectedDay);
    }

    /** Mirrors JS renderExGrid(d) data retrieval */
    public List<ExerciseEntry> getExercisesForSelectedDay() {
        return dayBuilder.getExercisesForDay(selectedDay);
    }

    // ── Schedule / Split ──────────────────────────────────────
    /** Mirrors JS setSplit(k) */
    public void setSplit(String splitKey) {
        if (splits.containsKey(splitKey)) this.currentSplit = splitKey;
    }

    public WorkoutSplit getCurrentSplit() {
        return splits.get(currentSplit);
    }

    public Map<String, WorkoutSplit> getAllSplits() {
        return Collections.unmodifiableMap(splits);
    }

    // ── Personal Bests ───────────────────────────────────────
    /** Mirrors JS logFromVDM() → logPBData() */
    public PersonalBestTracker.LogResult logSet(String exerciseName, double weightKg, int reps) {
        return pbTracker.logSet(exerciseName, weightKg, reps);
    }

    public Optional<PersonalBestTracker.PersonalBest> getPB(String exerciseName) {
        return pbTracker.getPB(exerciseName);
    }

    public List<PersonalBestTracker.PersonalBest> getHallOfFame() {
        return pbTracker.getHallOfFame();
    }

    // ── Health Calculator ────────────────────────────────────
    /** Mirrors JS calcH() + setGoal(m) */
    public void setGoalMode(HealthCalculator.Goal goal) { this.goalMode = goal; }
    public HealthCalculator.Goal getGoalMode()          { return goalMode; }

    public HealthCalculator.HealthProfile calculateHealth(
            double weightKg, double heightCm, int age, HealthCalculator.ActivityLevel level) {
        return HealthCalculator.calculate(weightKg, heightCm, age, level, goalMode);
    }

    // ── Timer ────────────────────────────────────────────────
    public RestTimer getTimer() { return timer; }

    /** Mirrors JS openTimer() + startTmr() called from logFromVDM() */
    public void startTimerAfterSet() {
        timer.reset(120);
        timer.start();
    }

    // ── Exercises ────────────────────────────────────────────
    public ExerciseDatabase getDatabase() { return db; }

    public Optional<ExerciseEntry> getExerciseById(int id) {
        return db.getById(id);
    }

    // ── Section Navigation ───────────────────────────────────
    public SectionController getSectionController() { return sectionCtrl; }

    // ── Swing GUI ─────────────────────────────────────────────
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> new GymFreaksGUI().show());
    }
}

// ─────────────────────────────────────────────────────────────
// GymFreaksGUI.java
// Swing desktop UI — Health Metrics + Hall of Fame
// Dark theme matching the GymFreaks aesthetic
// ─────────────────────────────────────────────────────────────
class GymFreaksGUI {

    // ── Colours ───────────────────────────────────────────────
    private static final java.awt.Color BG       = new java.awt.Color(0,   0,   0);
    private static final java.awt.Color CARD     = new java.awt.Color(17,  17,  17);
    private static final java.awt.Color CARD2    = new java.awt.Color(22,  22,  22);
    private static final java.awt.Color RED      = new java.awt.Color(255, 0,   60);
    private static final java.awt.Color RED_DIM  = new java.awt.Color(180, 0,   42);
    private static final java.awt.Color TEXT     = new java.awt.Color(232, 232, 232);
    private static final java.awt.Color MID      = new java.awt.Color(120, 120, 120);
    private static final java.awt.Color BORDER   = new java.awt.Color(35,  35,  35);
    private static final java.awt.Color GOLD     = new java.awt.Color(255, 215, 0);

    // ── Fonts ─────────────────────────────────────────────────
    private static final java.awt.Font F_TITLE  = new java.awt.Font("Dialog", java.awt.Font.BOLD,  22);
    private static final java.awt.Font F_HEAD   = new java.awt.Font("Dialog", java.awt.Font.BOLD,  13);
    private static final java.awt.Font F_BODY   = new java.awt.Font("Dialog", java.awt.Font.PLAIN, 13);
    private static final java.awt.Font F_MONO   = new java.awt.Font("Monospaced", java.awt.Font.BOLD, 28);
    private static final java.awt.Font F_SMALL  = new java.awt.Font("Dialog", java.awt.Font.PLAIN, 11);

    // ── State ─────────────────────────────────────────────────
    private final GymFreaksSession session = new GymFreaksSession();
    private javax.swing.JFrame     frame;

    // Health panel fields
    private javax.swing.JTextField tfWeight, tfHeight, tfAge;
    private javax.swing.JComboBox<String> cbActivity, cbGoal;
    private javax.swing.JLabel lblBMI, lblBMIcat, lblBMR, lblTDEE, lblGoalCal;

    // Hall of Fame panel fields
    private javax.swing.JTextField tfExercise, tfPBWeight, tfPBReps;
    private javax.swing.JPanel     hofListPanel;
    private javax.swing.JLabel     lblPBStatus;

    // ── Build & show ──────────────────────────────────────────
    public void show() {
        frame = new javax.swing.JFrame("GYMFREAKS — Dashboard");
        frame.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
        frame.setSize(960, 720);
        frame.setMinimumSize(new java.awt.Dimension(820, 600));
        frame.setBackground(BG);

        // Main layout — two columns side by side
        javax.swing.JPanel root = new javax.swing.JPanel(new java.awt.BorderLayout(0, 0));
        root.setBackground(BG);

        // Header bar
        root.add(buildHeader(), java.awt.BorderLayout.NORTH);

        // Two-column body
        javax.swing.JPanel body = new javax.swing.JPanel(new java.awt.GridLayout(1, 2, 12, 0));
        body.setBackground(BG);
        body.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 16, 16, 16));
        body.add(buildHealthPanel());
        body.add(buildHofPanel());
        root.add(body, java.awt.BorderLayout.CENTER);

        frame.setContentPane(root);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // ── Header ────────────────────────────────────────────────
    private javax.swing.JPanel buildHeader() {
        javax.swing.JPanel p = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 20, 14));
        p.setBackground(CARD);
        p.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 2, 0, RED));

        javax.swing.JLabel logo = new javax.swing.JLabel("⚡ GYMFREAKS");
        logo.setFont(F_TITLE);
        logo.setForeground(RED);
        p.add(logo);

        javax.swing.JLabel sub = new javax.swing.JLabel("Health Metrics  ·  Hall of Fame");
        sub.setFont(F_BODY);
        sub.setForeground(MID);
        p.add(sub);

        return p;
    }

    // ── Health Metrics Panel ──────────────────────────────────
    private javax.swing.JPanel buildHealthPanel() {
        javax.swing.JPanel outer = cardPanel();
        outer.setLayout(new java.awt.BorderLayout(0, 12));

        // Title
        javax.swing.JLabel title = new javax.swing.JLabel("📊  HEALTH METRICS");
        title.setFont(F_HEAD);
        title.setForeground(RED);
        title.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        outer.add(title, java.awt.BorderLayout.NORTH);

        // Inputs grid
        javax.swing.JPanel inputs = new javax.swing.JPanel(new java.awt.GridLayout(0, 2, 10, 10));
        inputs.setBackground(CARD);

        tfWeight   = darkField("82");
        tfHeight   = darkField("178");
        tfAge      = darkField("27");
        cbActivity = darkCombo(new String[]{
            "Sedentary (1.2)", "Light (1.375)", "Moderate (1.55)",
            "Very Active (1.725)", "Athlete (1.9)"});
        cbActivity.setSelectedIndex(2);
        cbGoal = darkCombo(new String[]{"Maintain", "Cut (-450 kcal)", "Bulk (+300 kcal)"});

        inputs.add(label("Weight (kg)"));   inputs.add(tfWeight);
        inputs.add(label("Height (cm)"));   inputs.add(tfHeight);
        inputs.add(label("Age"));           inputs.add(tfAge);
        inputs.add(label("Activity"));      inputs.add(cbActivity);
        inputs.add(label("Goal"));          inputs.add(cbGoal);

        // Calculate button
        javax.swing.JButton btnCalc = redButton("CALCULATE");
        btnCalc.addActionListener(e -> runHealthCalc());

        // Results grid
        javax.swing.JPanel results = new javax.swing.JPanel(new java.awt.GridLayout(0, 2, 10, 10));
        results.setBackground(CARD2);
        results.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(BORDER, 1),
            javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        lblBMI     = resultValue("—");
        lblBMIcat  = resultBadge("—");
        lblBMR     = resultValue("—");
        lblTDEE    = resultValue("—");
        lblGoalCal = resultValue("—");

        results.add(resultLabel("BMI"));         results.add(lblBMI);
        results.add(resultLabel("Category"));    results.add(lblBMIcat);
        results.add(resultLabel("BMR (kcal)"));  results.add(lblBMR);
        results.add(resultLabel("TDEE (kcal)")); results.add(lblTDEE);
        results.add(resultLabel("Goal (kcal)")); results.add(lblGoalCal);

        javax.swing.JPanel center = new javax.swing.JPanel();
        center.setLayout(new javax.swing.BoxLayout(center, javax.swing.BoxLayout.Y_AXIS));
        center.setBackground(CARD);
        center.add(inputs);
        center.add(vgap(10));
        center.add(btnCalc);
        center.add(vgap(14));
        center.add(results);

        outer.add(center, java.awt.BorderLayout.CENTER);
        return outer;
    }

    private void runHealthCalc() {
        try {
            double w = Double.parseDouble(tfWeight.getText().trim());
            double h = Double.parseDouble(tfHeight.getText().trim());
            int    a = Integer.parseInt(tfAge.getText().trim());

            double[] factors = {1.2, 1.375, 1.55, 1.725, 1.9};
            double factor = factors[cbActivity.getSelectedIndex()];
            HealthCalculator.ActivityLevel level = HealthCalculator.ActivityLevel.fromFactor(factor);

            HealthCalculator.Goal goal;
            switch (cbGoal.getSelectedIndex()) {
                case 1:  goal = HealthCalculator.Goal.CUT;  break;
                case 2:  goal = HealthCalculator.Goal.BULK; break;
                default: goal = HealthCalculator.Goal.MAINTAIN;
            }
            session.setGoalMode(goal);

            HealthCalculator.HealthProfile p = session.calculateHealth(w, h, a, level);

            lblBMI.setText(String.format("%.1f", p.bmi));
            lblBMIcat.setText(p.bmiCategory);
            updateBMIColour(p.bmiCategory);
            lblBMR.setText(String.format("%,d", p.bmr));
            lblTDEE.setText(String.format("%,d", p.tdee));
            lblGoalCal.setText(String.format("%,d", p.calorieGoal));

        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(frame,
                "Please enter valid numbers for weight, height and age.",
                "Input Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBMIColour(String cat) {
        java.awt.Color c;
        switch (cat) {
            case "UNDERWEIGHT": c = new java.awt.Color(100, 180, 255); break;
            case "NORMAL":      c = new java.awt.Color(60,  200, 100); break;
            case "OVERWEIGHT":  c = new java.awt.Color(255, 160, 0);   break;
            default:            c = RED;
        }
        lblBMIcat.setForeground(c);
    }

    // ── Hall of Fame Panel ────────────────────────────────────
    private javax.swing.JPanel buildHofPanel() {
        javax.swing.JPanel outer = cardPanel();
        outer.setLayout(new java.awt.BorderLayout(0, 12));

        // Title
        javax.swing.JLabel title = new javax.swing.JLabel("🏆  HALL OF FAME");
        title.setFont(F_HEAD);
        title.setForeground(GOLD);
        title.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        outer.add(title, java.awt.BorderLayout.NORTH);

        // Log form
        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridLayout(0, 2, 10, 10));
        form.setBackground(CARD);

        tfExercise = darkField("e.g. Barbell Squat");
        tfPBWeight = darkField("kg");
        tfPBReps   = darkField("reps");

        form.add(label("Exercise"));     form.add(tfExercise);
        form.add(label("Weight (kg)"));  form.add(tfPBWeight);
        form.add(label("Reps"));         form.add(tfPBReps);

        // Status label
        lblPBStatus = new javax.swing.JLabel(" ");
        lblPBStatus.setFont(F_SMALL);
        lblPBStatus.setForeground(GOLD);
        lblPBStatus.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        // Log button
        javax.swing.JButton btnLog = goldButton("+ LOG RECORD");
        btnLog.addActionListener(e -> logPB());

        // HOF list — scrollable
        hofListPanel = new javax.swing.JPanel();
        hofListPanel.setLayout(new javax.swing.BoxLayout(hofListPanel, javax.swing.BoxLayout.Y_AXIS));
        hofListPanel.setBackground(CARD2);

        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(hofListPanel);
        scroll.setBackground(CARD2);
        scroll.getViewport().setBackground(CARD2);
        scroll.setBorder(javax.swing.BorderFactory.createLineBorder(BORDER, 1));
        scroll.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        javax.swing.JPanel center = new javax.swing.JPanel();
        center.setLayout(new javax.swing.BoxLayout(center, javax.swing.BoxLayout.Y_AXIS));
        center.setBackground(CARD);
        center.add(form);
        center.add(vgap(8));
        center.add(btnLog);
        center.add(vgap(4));
        center.add(lblPBStatus);
        center.add(vgap(12));

        javax.swing.JLabel hofTitle = new javax.swing.JLabel("LEADERBOARD — sorted by weight");
        hofTitle.setFont(F_SMALL);
        hofTitle.setForeground(MID);
        hofTitle.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        center.add(hofTitle);
        center.add(vgap(6));
        center.add(scroll);

        outer.add(center, java.awt.BorderLayout.CENTER);
        refreshHofList();
        return outer;
    }

    private void logPB() {
        String name = tfExercise.getText().trim();
        String wStr = tfPBWeight.getText().trim();
        String rStr = tfPBReps.getText().trim();

        if (name.isEmpty() || name.equals("e.g. Barbell Squat")) {
            lblPBStatus.setForeground(RED);
            lblPBStatus.setText("⚠  Enter an exercise name.");
            return;
        }
        try {
            double w = Double.parseDouble(wStr);
            int    r = rStr.isEmpty() ? 1 : Integer.parseInt(rStr);

            PersonalBestTracker.LogResult result = session.logSet(name, w, r);

            if (result.isNewPB) {
                String msg = result.prevWeight != null
                    ? String.format("🏆  NEW PB!  %.1f kg  (prev: %.1f kg)", w, result.prevWeight)
                    : String.format("🏆  FIRST RECORD LOGGED — %.1f kg!", w);
                lblPBStatus.setForeground(GOLD);
                lblPBStatus.setText(msg);
                flashFrame();
            } else {
                lblPBStatus.setForeground(MID);
                lblPBStatus.setText(String.format(
                    "Logged %.1f kg  ·  Current PB: %.1f kg", w,
                    session.getPB(name).map(pb -> pb.weightKg).orElse(w)));
            }

            tfExercise.setText("");
            tfPBWeight.setText("");
            tfPBReps.setText("");
            refreshHofList();

        } catch (NumberFormatException ex) {
            lblPBStatus.setForeground(RED);
            lblPBStatus.setText("⚠  Weight must be a number.");
        }
    }

    private void refreshHofList() {
        hofListPanel.removeAll();
        List<PersonalBestTracker.PersonalBest> hof = session.getHallOfFame();

        if (hof.isEmpty()) {
            javax.swing.JLabel empty = new javax.swing.JLabel("  No records yet — log your first PB!");
            empty.setFont(F_BODY);
            empty.setForeground(MID);
            empty.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 12, 16, 12));
            hofListPanel.add(empty);
        } else {
            for (int i = 0; i < hof.size(); i++) {
                hofListPanel.add(buildHofRow(i + 1, hof.get(i)));
            }
        }
        hofListPanel.revalidate();
        hofListPanel.repaint();
    }

    private javax.swing.JPanel buildHofRow(int rank, PersonalBestTracker.PersonalBest pb) {
        javax.swing.JPanel row = new javax.swing.JPanel(new java.awt.BorderLayout(10, 0));
        row.setBackground(rank % 2 == 0 ? CARD2 : new java.awt.Color(25, 25, 25));
        row.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
            javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        row.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 46));

        // Rank badge
        String medal = rank == 1 ? "🥇" : rank == 2 ? "🥈" : rank == 3 ? "🥉" : String.format("#%d", rank);
        javax.swing.JLabel rankLbl = new javax.swing.JLabel(medal);
        rankLbl.setFont(rank <= 3 ? new java.awt.Font("Dialog", java.awt.Font.PLAIN, 18) : F_BODY);
        rankLbl.setForeground(rank == 1 ? GOLD : TEXT);
        rankLbl.setPreferredSize(new java.awt.Dimension(40, 30));

        // Exercise name
        javax.swing.JLabel nameLbl = new javax.swing.JLabel(pb.exerciseName);
        nameLbl.setFont(F_HEAD);
        nameLbl.setForeground(TEXT);

        // Weight + reps
        javax.swing.JLabel wtLbl = new javax.swing.JLabel(
            String.format("%.1f kg  ×  %d reps", pb.weightKg, pb.reps));
        wtLbl.setFont(F_BODY);
        wtLbl.setForeground(rank == 1 ? GOLD : RED);

        // Date
        javax.swing.JLabel dateLbl = new javax.swing.JLabel(pb.getFormattedDate());
        dateLbl.setFont(F_SMALL);
        dateLbl.setForeground(MID);

        javax.swing.JPanel right = new javax.swing.JPanel(new java.awt.BorderLayout(0, 2));
        right.setBackground(row.getBackground());
        right.add(wtLbl,  java.awt.BorderLayout.CENTER);
        right.add(dateLbl, java.awt.BorderLayout.EAST);

        row.add(rankLbl, java.awt.BorderLayout.WEST);
        row.add(nameLbl, java.awt.BorderLayout.CENTER);
        row.add(right,   java.awt.BorderLayout.EAST);

        return row;
    }

    // ── Flash frame red on new PB ─────────────────────────────
    private void flashFrame() {
        javax.swing.Timer t = new javax.swing.Timer(80, null);
        final int[] count = {0};
        t.addActionListener(e -> {
            frame.getContentPane().setBackground(count[0] % 2 == 0 ? RED_DIM : BG);
            if (++count[0] >= 6) t.stop();
        });
        t.start();
    }

    // ── UI helpers ────────────────────────────────────────────
    private javax.swing.JPanel cardPanel() {
        javax.swing.JPanel p = new javax.swing.JPanel();
        p.setBackground(CARD);
        p.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(BORDER, 1),
            javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        return p;
    }

    private javax.swing.JTextField darkField(String placeholder) {
        javax.swing.JTextField f = new javax.swing.JTextField(placeholder);
        f.setBackground(new java.awt.Color(10, 10, 10));
        f.setForeground(TEXT);
        f.setCaretColor(RED);
        f.setFont(F_BODY);
        f.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(BORDER, 1),
            javax.swing.BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        return f;
    }

    private javax.swing.JComboBox<String> darkCombo(String[] items) {
        javax.swing.JComboBox<String> cb = new javax.swing.JComboBox<>(items);
        cb.setBackground(new java.awt.Color(10, 10, 10));
        cb.setForeground(TEXT);
        cb.setFont(F_BODY);
        return cb;
    }

    private javax.swing.JLabel label(String text) {
        javax.swing.JLabel l = new javax.swing.JLabel(text);
        l.setFont(F_SMALL);
        l.setForeground(MID);
        return l;
    }

    private javax.swing.JLabel resultLabel(String text) {
        javax.swing.JLabel l = new javax.swing.JLabel(text);
        l.setFont(F_SMALL);
        l.setForeground(MID);
        return l;
    }

    private javax.swing.JLabel resultValue(String text) {
        javax.swing.JLabel l = new javax.swing.JLabel(text);
        l.setFont(F_MONO);
        l.setForeground(TEXT);
        return l;
    }

    private javax.swing.JLabel resultBadge(String text) {
        javax.swing.JLabel l = new javax.swing.JLabel(text);
        l.setFont(F_HEAD);
        l.setForeground(MID);
        return l;
    }

    private javax.swing.JButton redButton(String text) {
        javax.swing.JButton b = new javax.swing.JButton(text);
        b.setBackground(RED);
        b.setForeground(java.awt.Color.WHITE);
        b.setFont(F_HEAD);
        b.setFocusPainted(false);
        b.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 20, 10, 20));
        b.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { b.setBackground(RED_DIM); }
            public void mouseExited(java.awt.event.MouseEvent e)  { b.setBackground(RED); }
        });
        return b;
    }

    private javax.swing.JButton goldButton(String text) {
        javax.swing.JButton b = new javax.swing.JButton(text);
        b.setBackground(new java.awt.Color(180, 140, 0));
        b.setForeground(java.awt.Color.BLACK);
        b.setFont(F_HEAD);
        b.setFocusPainted(false);
        b.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 20, 10, 20));
        b.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { b.setBackground(GOLD); }
            public void mouseExited(java.awt.event.MouseEvent e)  { b.setBackground(new java.awt.Color(180,140,0)); }
        });
        return b;
    }

    private javax.swing.Box.Filler vgap(int h) {
        return new javax.swing.Box.Filler(
            new java.awt.Dimension(0, h), new java.awt.Dimension(0, h),
            new java.awt.Dimension(Short.MAX_VALUE, h));
    }
}