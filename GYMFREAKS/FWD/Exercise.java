// ============================================================
// GYMFREAKS — GymFreaksBackend.java
// Java Backend Classes (split into separate .java files in
// production — combined here for reference)
// ============================================================
package com.gymfreaks;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.*;

// ─────────────────────────────────────────────────────────────
// Exercise.java
// Core data model: name, videoPath, muscleID, dayID, cues
// ─────────────────────────────────────────────────────────────
public class Exercise {

    public enum MuscleGroup {
        CHEST, FRONT_DELT, SIDE_DELT, REAR_DELT,
        LATS, TRAPS, BICEP, TRICEP,
        QUADS, HAMSTRINGS, CALVES, ABS, CORE
    }

    private final int           id;
    private final String        name;
    private final String        tag;             // UI label e.g. "UPPER CHEST"
    private final String        category;        // "Compound" | "Isolation"
    private final String        videoPath;       // served as static resource
    private final String        sets;            // e.g. "4×8"
    private final double        defaultWeight;   // kg
    private final List<Integer> dayIDs;          // 0=Mon … 6=Sun
    private final List<MuscleGroup> primaryMuscles;
    private final List<MuscleGroup> secondaryMuscles;
    private final List<String>  formCues;
    private final List<String>  commonMistakes;  // simplified — use MistakePair in prod

    public Exercise(int id, String name, String tag, String category,
                    String videoPath, String sets, double defaultWeight,
                    List<Integer> dayIDs,
                    List<MuscleGroup> primary, List<MuscleGroup> secondary,
                    List<String> formCues, List<String> mistakes) {
        this.id               = id;
        this.name             = name;
        this.tag              = tag;
        this.category         = category;
        this.videoPath        = videoPath;
        this.sets             = sets;
        this.defaultWeight    = defaultWeight;
        this.dayIDs           = Collections.unmodifiableList(dayIDs);
        this.primaryMuscles   = Collections.unmodifiableList(primary);
        this.secondaryMuscles = Collections.unmodifiableList(secondary);
        this.formCues         = Collections.unmodifiableList(formCues);
        this.commonMistakes   = Collections.unmodifiableList(mistakes);
    }

    // Getters
    public int getId()                         { return id; }
    public String getName()                    { return name; }
    public String getTag()                     { return tag; }
    public String getVideoPath()               { return videoPath; }
    public List<Integer> getDayIDs()           { return dayIDs; }
    public List<MuscleGroup> getPrimaryMuscles()   { return primaryMuscles; }
    public List<MuscleGroup> getSecondaryMuscles() { return secondaryMuscles; }
    public List<String> getFormCues()          { return formCues; }
    public List<String> getCommonMistakes()    { return commonMistakes; }
    public String getSets()                    { return sets; }
    public double getDefaultWeight()           { return defaultWeight; }

    @Override
    public String toString() {
        return String.format("Exercise{id=%d, name='%s', tag='%s', days=%s}", id, name, tag, dayIDs);
    }
}


// ─────────────────────────────────────────────────────────────
// ExerciseManager.java
// In-memory library of all exercises; maps day to exercises
// ─────────────────────────────────────────────────────────────
class ExerciseManager {

    private final List<Exercise> library = buildLibrary();
    private final Map<Integer, List<Exercise>> dayMap = new HashMap<>();

    public ExerciseManager() {
        for (int d = 0; d < 7; d++) {
            final int day = d;
            dayMap.put(d, library.stream()
                .filter(e -> e.getDayIDs().contains(day))
                .collect(Collectors.toList()));
        }
    }

    public List<Exercise> getExercisesForDay(int dayIndex) {
        return dayMap.getOrDefault(dayIndex, Collections.emptyList());
    }

    public Optional<Exercise> getById(int id) {
        return library.stream().filter(e -> e.getId() == id).findFirst();
    }

    public List<Exercise> getByMuscleGroup(Exercise.MuscleGroup group) {
        return library.stream()
            .filter(e -> e.getPrimaryMuscles().contains(group))
            .collect(Collectors.toList());
    }

    // ── Exercise Library ─────────────────────────────────────
    private List<Exercise> buildLibrary() {
        List<Exercise> list = new ArrayList<>();

        // PUSH exercises (Mon=0, Thu=3)
        list.add(new Exercise(1, "Barbell Bench Press", "CHEST", "Compound",
            "/static/videos/bench_press.mp4", "4×8", 80.0,
            Arrays.asList(0, 3),
            Arrays.asList(Exercise.MuscleGroup.CHEST),
            Arrays.asList(Exercise.MuscleGroup.FRONT_DELT, Exercise.MuscleGroup.TRICEP),
            Arrays.asList("Retract scapula before unracking", "Slight arch, natural spine",
                          "Bar path: low chest to over shoulders", "Drive feet into floor"),
            Arrays.asList("Bouncing bar off chest", "Elbows at 90°", "Butt off bench")));

        list.add(new Exercise(2, "Incline Dumbbell Press", "UPPER CHEST", "Compound",
            "/static/videos/incline_db_press.mp4", "4×10", 30.0,
            Arrays.asList(0, 3),
            Arrays.asList(Exercise.MuscleGroup.CHEST),
            Arrays.asList(Exercise.MuscleGroup.FRONT_DELT, Exercise.MuscleGroup.TRICEP),
            Arrays.asList("Bench at 30-45° only", "Full stretch at bottom", "Squeeze at top"),
            Arrays.asList("Bench too steep", "Half reps", "Not touching chest")));

        list.add(new Exercise(3, "Overhead Press", "SHOULDERS", "Compound",
            "/static/videos/ohp.mp4", "4×6", 60.0,
            Arrays.asList(0, 3),
            Arrays.asList(Exercise.MuscleGroup.FRONT_DELT, Exercise.MuscleGroup.SIDE_DELT),
            Arrays.asList(Exercise.MuscleGroup.TRICEP, Exercise.MuscleGroup.TRAPS),
            Arrays.asList("Brace core hard", "Bar over mid-foot", "Full lockout at top"),
            Arrays.asList("Bar drifting forward", "Not locking out", "Hyperextending back")));

        list.add(new Exercise(4, "Lateral Raises", "SIDE DELT", "Isolation",
            "/static/videos/lateral_raise.mp4", "4×15", 12.0,
            Arrays.asList(0, 3),
            Arrays.asList(Exercise.MuscleGroup.SIDE_DELT),
            Arrays.asList(Exercise.MuscleGroup.TRAPS),
            Arrays.asList("Lead with elbows", "Stop at shoulder height", "3-second negative"),
            Arrays.asList("Using momentum", "Going too heavy", "Raising above shoulder")));

        list.add(new Exercise(5, "Tricep Pushdowns", "TRICEPS", "Isolation",
            "/static/videos/tricep_pushdowns.mp4", "3×12", 40.0,
            Arrays.asList(0, 3),
            Arrays.asList(Exercise.MuscleGroup.TRICEP),
            Collections.emptyList(),
            Arrays.asList("Elbows locked at sides", "Full lockout at bottom", "Control the return"),
            Arrays.asList("Elbows flaring", "Partial reps", "Too heavy")));

        // PULL exercises (Tue=1, Fri=4)
        list.add(new Exercise(7, "Deadlift", "BACK", "Compound",
            "/static/videos/deadlift.mp4", "4×5", 140.0,
            Arrays.asList(1, 4),
            Arrays.asList(Exercise.MuscleGroup.LATS, Exercise.MuscleGroup.TRAPS),
            Arrays.asList(Exercise.MuscleGroup.HAMSTRINGS, Exercise.MuscleGroup.QUADS),
            Arrays.asList("Bar over mid-foot", "Chest up, lats engaged", "Push floor away"),
            Arrays.asList("Rounding lower back", "Bar drifting away", "Jerking the bar")));

        list.add(new Exercise(8, "Pull-ups / Weighted", "LATS", "Compound",
            "/static/videos/pullups.mp4", "4×8", 0.0,
            Arrays.asList(1, 4),
            Arrays.asList(Exercise.MuscleGroup.LATS),
            Arrays.asList(Exercise.MuscleGroup.BICEP, Exercise.MuscleGroup.REAR_DELT),
            Arrays.asList("Dead hang start", "Drive elbows down and back", "Full extension at bottom"),
            Arrays.asList("Kipping", "Short ROM", "Swinging")));

        // LEG exercises (Wed=2, Sat=5)
        list.add(new Exercise(13, "Barbell Squat", "QUADS", "Compound",
            "/static/videos/squat.mp4", "5×5", 120.0,
            Arrays.asList(2, 5),
            Arrays.asList(Exercise.MuscleGroup.QUADS),
            Arrays.asList(Exercise.MuscleGroup.HAMSTRINGS, Exercise.MuscleGroup.CALVES),
            Arrays.asList("Hip-width stance", "Break hips and knees simultaneously", "Hit depth"),
            Arrays.asList("Good morning squat", "Knee cave", "High heels", "Quarter squats")));

        list.add(new Exercise(14, "Romanian Deadlift", "HAMSTRINGS", "Compound",
            "/static/videos/rdl.mp4", "4×10", 80.0,
            Arrays.asList(2, 5),
            Arrays.asList(Exercise.MuscleGroup.HAMSTRINGS),
            Arrays.asList(Exercise.MuscleGroup.LATS),
            Arrays.asList("Micro-bend in knees", "Hinge from hips — push them back", "Bar drags down thighs"),
            Arrays.asList("Bending knees too much", "Bar drifting forward", "Not hinging enough")));

        return list;
    }
}


// ─────────────────────────────────────────────────────────────
// ScheduleManager.java
// Maps day-of-week to workout type automatically
// ─────────────────────────────────────────────────────────────
class ScheduleManager {

    public enum WorkoutType { PUSH, PULL, LEGS, REST }

    public static class DaySchedule {
        public final DayOfWeek dayOfWeek;
        public final WorkoutType type;
        public final String title;
        public final String muscles;
        public final String intensity;
        public final int exerciseCount;
        public final int estimatedMinutes;

        public DaySchedule(DayOfWeek d, WorkoutType t, String title, String muscles, String intensity, int exCount, int mins) {
            this.dayOfWeek = d; this.type = t; this.title = title;
            this.muscles = muscles; this.intensity = intensity;
            this.exerciseCount = exCount; this.estimatedMinutes = mins;
        }
    }

    private static final Map<DayOfWeek, DaySchedule> SCHEDULE = new LinkedHashMap<>();

    static {
        SCHEDULE.put(DayOfWeek.MONDAY,    new DaySchedule(DayOfWeek.MONDAY,    WorkoutType.PUSH, "PUSH DAY", "Chest · Shoulders · Triceps", "HIGH",    6, 75));
        SCHEDULE.put(DayOfWeek.TUESDAY,   new DaySchedule(DayOfWeek.TUESDAY,   WorkoutType.PULL, "PULL DAY", "Back · Biceps · Rear Delts",  "HIGH",    6, 70));
        SCHEDULE.put(DayOfWeek.WEDNESDAY, new DaySchedule(DayOfWeek.WEDNESDAY, WorkoutType.LEGS, "LEG DAY",  "Quads · Hams · Glutes · Calves", "EXTREME", 6, 85));
        SCHEDULE.put(DayOfWeek.THURSDAY,  new DaySchedule(DayOfWeek.THURSDAY,  WorkoutType.PUSH, "PUSH DAY", "Chest · Shoulders · Triceps", "HIGH",    6, 70));
        SCHEDULE.put(DayOfWeek.FRIDAY,    new DaySchedule(DayOfWeek.FRIDAY,    WorkoutType.PULL, "PULL DAY", "Back · Biceps · Rear Delts",  "HIGH",    6, 70));
        SCHEDULE.put(DayOfWeek.SATURDAY,  new DaySchedule(DayOfWeek.SATURDAY,  WorkoutType.LEGS, "LEG DAY",  "Quads · Hams · Glutes · Calves", "HIGH",  6, 80));
        SCHEDULE.put(DayOfWeek.SUNDAY,    new DaySchedule(DayOfWeek.SUNDAY,    WorkoutType.REST, "REST DAY", "Active Recovery · Mobility",  "RECOVERY", 0, 0));
    }

    /** Automatically resolve today's schedule from system clock */
    public static DaySchedule getTodaySchedule() {
        return SCHEDULE.get(LocalDate.now().getDayOfWeek());
    }

    public static DaySchedule getForDay(DayOfWeek day) {
        return SCHEDULE.get(day);
    }

    public static Collection<DaySchedule> getFullWeek() {
        return SCHEDULE.values();
    }

    /** Convert Java DayOfWeek (Mon=1) to frontend dayIndex (Mon=0) */
    public static int toFrontendIndex(DayOfWeek day) {
        return day.getValue() - 1; // Mon=0 ... Sun=6
    }
}


// ─────────────────────────────────────────────────────────────
// HealthCalculator.java
// BMI / BMR / TDEE computation
// ─────────────────────────────────────────────────────────────
class HealthCalculator {

    public enum ActivityLevel {
        SEDENTARY(1.2),
        LIGHT(1.375),
        MODERATE(1.55),
        VERY_ACTIVE(1.725),
        ATHLETE(1.9);
        final double factor;
        ActivityLevel(double f) { this.factor = f; }
    }

    public enum Goal { CUT, MAINTAIN, BULK }

    public static double computeBMI(double weightKg, double heightCm) {
        double hm = heightCm / 100.0;
        return Math.round((weightKg / (hm * hm)) * 10.0) / 10.0;
    }

    public static String getBMICategory(double bmi) {
        if (bmi < 18.5) return "UNDERWEIGHT";
        if (bmi < 25.0) return "NORMAL";
        if (bmi < 30.0) return "OVERWEIGHT";
        return "OBESE";
    }

    /** Mifflin-St Jeor BMR (male) */
    public static int computeBMR(double weightKg, double heightCm, int age) {
        return (int) Math.round((10 * weightKg) + (6.25 * heightCm) - (5 * age) + 5);
    }

    public static int computeTDEE(double weightKg, double heightCm, int age, ActivityLevel level) {
        return (int) Math.round(computeBMR(weightKg, heightCm, age) * level.factor);
    }

    public static int getCalorieGoal(int tdee, Goal goal) {
        switch (goal) {
            case CUT:      return tdee - 450;
            case BULK:     return tdee + 300;
            case MAINTAIN: default: return tdee;
        }
    }

    public static Map<String, Object> getFullProfile(double weightKg, double heightCm, int age, ActivityLevel level, Goal goal) {
        double bmi = computeBMI(weightKg, heightCm);
        int bmr    = computeBMR(weightKg, heightCm, age);
        int tdee   = computeTDEE(weightKg, heightCm, age, level);
        int target = getCalorieGoal(tdee, goal);
        Map<String, Object> p = new LinkedHashMap<>();
        p.put("bmi", bmi);
        p.put("bmiCategory", getBMICategory(bmi));
        p.put("bmr", bmr);
        p.put("tdee", tdee);
        p.put("calorieGoal", target);
        p.put("goalMode", goal.name());
        return p;
    }
}


// ─────────────────────────────────────────────────────────────
// PersonalBestTracker.java
// Store and retrieve Personal Bests; trigger Red Flash on new PB
// ─────────────────────────────────────────────────────────────
class PersonalBestTracker {

    public static class PersonalBest {
        public final String exerciseName;
        public final double weightKg;
        public final int reps;
        public final LocalDateTime achievedAt;
        PersonalBest(String name, double w, int r) {
            this.exerciseName = name; this.weightKg = w; this.reps = r;
            this.achievedAt = LocalDateTime.now();
        }
        public String getFormattedDate() {
            return achievedAt.format(DateTimeFormatter.ofPattern("MMM d"));
        }
    }

    public static class LogResult {
        public final boolean isNewPB;
        public final Double  prevWeight;   // null if first entry
        LogResult(boolean isNew, Double prev) { this.isNewPB = isNew; this.prevWeight = prev; }
    }

    private final Map<String, PersonalBest> bests  = new LinkedHashMap<>();
    private final List<Map<String, Object>> allLogs = new ArrayList<>();

    /**
     * Log a set. Returns whether it's a new PB.
     * When isNewPB == true, the frontend should trigger the Red Flash CSS animation.
     */
    public LogResult logSet(String exerciseName, double weightKg, int reps) {
        Map<String, Object> log = new LinkedHashMap<>();
        log.put("exercise", exerciseName);
        log.put("weight", weightKg);
        log.put("reps", reps);
        log.put("volume", weightKg * reps);
        log.put("timestamp", LocalDateTime.now().toString());
        allLogs.add(log);

        PersonalBest existing = bests.get(exerciseName);
        boolean isNew = (existing == null || weightKg > existing.weightKg);
        Double prev   = existing != null ? existing.weightKg : null;
        if (isNew) bests.put(exerciseName, new PersonalBest(exerciseName, weightKg, reps));

        return new LogResult(isNew, prev);
    }

    public Optional<PersonalBest> getPB(String name) {
        return Optional.ofNullable(bests.get(name));
    }

    /** Returns all PBs sorted by weight DESC — Hall of Fame list */
    public List<PersonalBest> getHallOfFame() {
        return bests.values().stream()
            .sorted(Comparator.comparingDouble((PersonalBest pb) -> pb.weightKg).reversed())
            .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getTodayLogs() {
        String today = LocalDate.now().toString();
        return allLogs.stream()
            .filter(l -> l.get("timestamp").toString().startsWith(today))
            .collect(Collectors.toList());
    }
}


// ─────────────────────────────────────────────────────────────
// RestTimer.java
// Countdown timer; REST endpoint returns status JSON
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

    public void start() {
        if (state == State.IDLE || state == State.PAUSED) {
            startEpochMs = System.currentTimeMillis();
            state = State.RUNNING;
        }
    }

    public void pause() {
        if (state == State.RUNNING) { sync(); state = State.PAUSED; }
    }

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

    public Map<String, Object> getStatus() {
        sync();
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("state",       state.name());
        s.put("remaining",   remainingSeconds);
        s.put("total",       totalSeconds);
        s.put("progressPct", totalSeconds > 0 ? (1.0 - (double)remainingSeconds/totalSeconds)*100 : 0);
        s.put("display",     String.format("%02d:%02d", remainingSeconds/60, remainingSeconds%60));
        return s;
    }

    public boolean isComplete() { sync(); return state == State.COMPLETE; }
}


// ─────────────────────────────────────────────────────────────
// GymFreaksApp.java — Spring Boot REST Controller sketch
// ─────────────────────────────────────────────────────────────
/*
@SpringBootApplication
@RestController
@RequestMapping("/api")
public class GymFreaksApp {

    private final ExerciseManager   exMgr   = new ExerciseManager();
    private final PersonalBestTracker pbTracker = new PersonalBestTracker();
    private final Map<String, RestTimer> timers = new ConcurrentHashMap<>();

    public static void main(String[] args) { SpringApplication.run(GymFreaksApp.class, args); }

    // Exercise endpoints
    @GetMapping("/exercises/day/{dayIndex}")
    public List<Exercise> getByDay(@PathVariable int dayIndex) {
        return exMgr.getExercisesForDay(dayIndex);
    }

    @GetMapping("/exercises/{id}")
    public Exercise getById(@PathVariable int id) {
        return exMgr.getById(id).orElseThrow();
    }

    // Schedule
    @GetMapping("/schedule/today")
    public ScheduleManager.DaySchedule getToday() {
        return ScheduleManager.getTodaySchedule();
    }

    // Health
    @PostMapping("/health")
    public Map<String,Object> calcHealth(@RequestBody Map<String,Object> body) {
        return HealthCalculator.getFullProfile(
            ((Number)body.get("weight")).doubleValue(),
            ((Number)body.get("height")).doubleValue(),
            ((Number)body.get("age")).intValue(),
            HealthCalculator.ActivityLevel.valueOf(body.get("activity").toString()),
            HealthCalculator.Goal.valueOf(body.get("goal").toString())
        );
    }

    // Personal Bests
    @PostMapping("/pb/log")
    public PersonalBestTracker.LogResult logPB(@RequestBody Map<String,Object> body) {
        return pbTracker.logSet(
            body.get("exercise").toString(),
            ((Number)body.get("weight")).doubleValue(),
            ((Number)body.get("reps")).intValue()
        );
    }

    @GetMapping("/pb/hall-of-fame")
    public List<PersonalBestTracker.PersonalBest> getHOF() {
        return pbTracker.getHallOfFame();
    }

    // Timer
    @PostMapping("/timer/{sessionId}/start")
    public Map<String,Object> startTimer(@PathVariable String sessionId,
                                          @RequestParam(defaultValue="120") int duration) {
        RestTimer t = timers.computeIfAbsent(sessionId, k -> new RestTimer(duration));
        t.start();
        return t.getStatus();
    }

    @GetMapping("/timer/{sessionId}/status")
    public Map<String,Object> timerStatus(@PathVariable String sessionId) {
        RestTimer t = timers.getOrDefault(sessionId, new RestTimer(120));
        return t.getStatus();
    }

    // Serve exercise video files
    @GetMapping("/videos/{filename}")
    public ResponseEntity<Resource> serveVideo(@PathVariable String filename) throws Exception {
        Path path = Paths.get("/data/videos", filename);
        Resource resource = new UrlResource(path.toUri());
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType("video/mp4"))
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
            .body(resource);
    }
}
*/