# End-to-End Scenario: Marco Falls Behind and Recovers

## Scenario of Challenge and Recovery

**Date:** Monday, February 10, 2026, 8:00 AM

Marco is taking two courses: CSE 110 and MATH 20. He opens Student Clock to get organized for the quarter.

### Step 1: Set Up Weekly Study Hours and Courses (Story 1, 5)
Marco commits to studying 20 hours per week. He creates two courses:
- CSE 110 (Software Engineering)
- MATH 20 (Calculus I)

The dashboard shows "Study Hours Left: 20:00" in HH:MM format.

### Step 2: Create a Series for Weekly Homeworks (Story 6)
Marco knows MATH 20 has weekly homework assignments, so he creates a **Series**:
- Series name: "Weekly Homework"
- Course: MATH 20
- Late submission policy: 2 days late allowed (Story 7)

He adds the first homework:
- HW1: Start 2/10 (Monday), Due 2/14 (Friday) 11:59 PM, Estimated 4 hours
- Late deadline: 2/16 (Sunday) 11:59 PM

### Step 3: Add CSE 110 Assignments
Marco adds CSE 110 assignments:
- Lab 2: Start 2/10, Due 2/13 (Thursday) 11:59 PM, Estimated 3 hours
- Project Proposal: Start 2/10, Due 2/17 (Monday) 11:59 PM, Estimated 6 hours

**Total work planned:** 4 + 3 + 6 = 13 hours

### Step 4: Monday Evening - Check Dashboard (Story 8a, 8b)
Marco checks the Priority View (Dashboard). All assignments show **white** (on track):
- Lab 2: 0 of 3 hours, 0% behind, due in 3 days
- HW1: 0 of 4 hours, 0% behind, due in 4 days
- Project Proposal: 0 of 6 hours, 0% behind, due in 7 days

**Study Status: On Track** (Story 10)

Marco feels good and decides to start tomorrow.

### Step 5: Tuesday - No Work Done
**Tuesday, February 11, 2026**

Marco gets distracted playing video games. He doesn't log any work.

**Dashboard now shows:**
- Lab 2: **Yellow** (25-49% behind - due in 2 days, 0% complete)
- HW1: **White** (still on track - due in 3 days)
- Project Proposal: **White** (due in 6 days)

**Study Status: Yellow** - "You're falling behind on some assignments"

### Step 6: Wednesday - Still No Work
**Wednesday, February 12, 2026**

Marco is still procrastinating. No work logged.

**Dashboard now shows:**
- Lab 2: **Orange** (50-74% behind - due TOMORROW, 0% complete)
- HW1: **Yellow** (25-49% behind - due in 2 days, 0% complete)
- Project Proposal: **White** (still on track)

**Study Status: Orange** - "You're significantly behind on 2 assignments, 7 hours behind overall"

**Focused "Behind" Display (Story 8a):** Dashboard only shows Lab 2 and HW1 (the behind assignments). Project Proposal is hidden because it's on track.

### Step 7: Thursday Morning - Panic Mode!
**Thursday, February 13, 2026, 8:00 AM**

Marco wakes up and checks Student Clock.

**Dashboard shows:**
- Lab 2: **Red** (75-100% behind - due TONIGHT at 11:59 PM, 0% complete!)
- HW1: **Orange** (50-74% behind - due tomorrow, 0% complete)

**Study Status: Red** - "CRITICAL: You're far behind! 7 hours of work due within 48 hours"

**Only Lab 2 and HW1 show** - Project Proposal is still on track and hidden from focused display.

Marco realizes he needs to act NOW!

### Step 8: Thursday - Emergency Work Session (Story 3)
**Thursday, February 13, 2026**

Marco skips his afternoon class and works frantically:
- 2:00 PM - 5:00 PM: Lab 2 (3 hours)
- He marks Lab 2 as complete at 5:00 PM

**Dashboard update:**
- Lab 2: ✓ Completed
- HW1: **Red** (75-100% behind - due tomorrow, 0% complete)

**Study Status: Orange** - "4 hours behind on 1 assignment"

**Study Hours Remaining:** 17:00 (20 - 3 = 17 hours left this week)

### Step 9: Friday - Working on Late Assignment (Story 7)
**Friday, February 14, 2026**

Marco works on HW1 but can't finish by the 11:59 PM deadline.
- 10:00 AM - 12:00 PM: HW1 (2 hours logged)
- 11:59 PM passes - HW1 is now PAST DUE

**Dashboard shows:**
- HW1: **Orange** (still showing - late deadline is Sunday, 2 of 4 hours done, 50% complete)

**The assignment doesn't disappear** because late submissions are allowed until Sunday!

**Study Status: Yellow** - "1 assignment past due date but within late submission window"

### Step 10: Saturday - Finish Late Assignment
**Saturday, February 15, 2026**

Marco finishes HW1:
- 1:00 PM - 3:00 PM: HW1 (2 more hours)
- Marks HW1 as complete

**Dashboard shows:**
- HW1: ✓ Completed (submitted 1 day late, but within allowed window)

**Study Status: On Track** - "All current assignments complete!"

**Study Hours Remaining:** 13:00 (17 - 2 - 2 = 13 hours)

### Step 11: Series Auto-Start (Story 6)
**Sunday, February 16, 2026**

HW1's late deadline (Sunday 11:59 PM) passes. Student Clock **automatically starts HW2**:
- HW2: Start 2/16, Due 2/21 (Friday) 11:59 PM, Estimated 4 hours
- Late deadline: 2/23 (Sunday) 11:59 PM (inherited from series)

Marco didn't have to manually create HW2 - the series did it automatically!

**Dashboard shows:**
- Project Proposal: **White** (due tomorrow, 0% complete)
- HW2: **White** (due in 5 days, auto-created from series)

### Step 12: Check Big Picture Chart (Story 11)
**Sunday evening, February 16, 2026**

Marco clicks "Big Picture" to see his burn down chart.

**The chart shows (Story 11, 12a, 12b):**
- X-axis: 2/10 (Monday) through 2/17 (Monday)
- Y-axis: Hours remaining (started at 13 hours)
- **Ideal line:** Slopes down evenly from 13 to 0
- **Actual line:**
  - Flat from 2/10-2/13 (no work - procrastinating)
  - Drops 3 hours on 2/13 (Lab 2)
  - Drops 2 hours on 2/14 (HW1 partial)
  - Drops 2 hours on 2/15 (HW1 finished)
  - Currently at 6 hours remaining

**Line segment coloring (Story 12a):**
- First drop (3 hrs): **Purple** (CSE 110 - Lab 2)
- Second drop (2 hrs): **Green** (MATH 20 - HW1)
- Third drop (2 hrs): **Green** (MATH 20 - HW1)

**Tooltips (Story 12b):**
- Hover over first purple line: "Lab 2, 3 hours, CSE 110"
- Hover over green lines: "Weekly Homework HW1, 2 hours, MATH 20"

Marco can **visually see** he fell behind early in the week (flat line) but caught up Thursday-Saturday.

### Step 13: Monday - Start Project on Time
**Monday, February 17, 2026**

Project Proposal is due today! Marco works:
- 9:00 AM - 12:00 PM: Project Proposal (3 hours)
- 2:00 PM - 5:00 PM: Project Proposal (3 hours)
- Marks complete at 5:00 PM, well before 11:59 PM deadline

**Dashboard shows:**
- Project Proposal: ✓ Completed (on time!)
- HW2: **White** (due Friday, on track)

**Study Status: On Track**

**Study Hours Remaining:** 07:00 (13 - 6 = 7 hours left this week)

### Outcome
Marco learned from his mistakes:
- ✅ Completed all 3 assignments (1 late but within grace period)
- ✅ Used 13 of 20 weekly study hours
- ✅ Saw warning colors (white → yellow → orange → red) work as designed
- ✅ Benefited from late submission grace period
- ✅ Series auto-created HW2 for him
- ✅ Visual burn down chart showed his procrastination pattern
- ⚠️ Lesson learned: Don't wait until the last minute!

---

## User Stories Exercised

1. ✅ Story 1: Weekly study hours countdown (HH:MM format)
2. ✅ Story 2: Assignment tracking (multiple assignments)
3. ✅ Story 3: Progress tracking (time logging)
4. ✅ Story 4: Track progress across all assignments
5. ✅ Story 5: Assignments organized by course
6. ✅ **Story 6: Series (auto-start HW2 after HW1's late deadline)**
7. ✅ **Story 7: Late submission policies (2-day grace period)**
8. ✅ **Story 8a: Focused "behind" display (only shows behind assignments)**
9. ✅ **Story 8b: Color highlighting (white → yellow → orange → red)**
10. ✅ Story 9: Show all open assignments (Full View)
11. ✅ **Story 10: Overall study status (On Track → Yellow → Orange → Red)**
12. ✅ **Story 11: Big Picture chart (visual burn down)**
13. ✅ **Story 12a: Line segments colored by course (purple CSE, green MATH)**
14. ✅ **Story 12b: Tooltips on line segments**
15. ✅ Story 13: Persistence

---

## New Stories Validated (Not in Sarah's Scenario)

### ✅ Story 6: Series Auto-Start
**Validation:**
- HW1 created manually in MATH 20 "Weekly Homework" series
- HW1 completed Saturday (1 day late)
- HW1's late deadline passes Sunday 11:59 PM
- **HW2 automatically created** Monday with same settings
- HW2 inherits late policy (2 days) from series

### ✅ Story 7: Late Submission Policy
**Validation:**
- HW1 due Friday 11:59 PM
- Late submissions allowed until Sunday 11:59 PM (2 days)
- Marco misses Friday deadline (assignment stays visible)
- Completes Saturday (within grace period)
- Assignment marked complete (not failed)
- Priority calculation considers late date, not original due date

### ✅ Story 8a: Focused "Behind" Display
**Validation:**
- Monday: All 3 assignments visible (all white/on track)
- Tuesday: Lab 2 turns yellow, still shows all 3
- Wednesday: Lab 2 orange, HW1 yellow, Project Proposal **hidden** (on track)
- Dashboard **only shows assignments needing attention**
- Full View still shows all assignments

### ✅ Story 8b: Color Highlighting by % Behind
**Validation:**
- **White (0-24% behind):** Monday (all assignments), Project Proposal (all week)
- **Yellow (25-49%):** Lab 2 on Tuesday, HW1 on Wednesday
- **Orange (50-74%):** Lab 2 on Wednesday, HW1 on Thursday morning
- **Red (75-100%):** Lab 2 on Thursday (due that day, 0% complete)
- Colors update dynamically as due dates approach

### ✅ Story 10: Overall Study Status
**Validation:**
- **On Track:** Monday evening (all assignments white)
- **Yellow:** Tuesday (1 assignment yellow, "falling behind on some")
- **Orange:** Wednesday (2 assignments behind, "7 hours behind overall")
- **Red:** Thursday morning (critical, "7 hours due within 48 hours")
- **Back to Green:** After completing assignments
- Aggregates across all assignments, not just individual

### ✅ Story 11: Big Picture Chart
**Validation:**
- X-axis: Date range (2/10 - 2/17)
- Y-axis: Hours remaining (0-13)
- Ideal line: Linear slope (13 → 0)
- Actual line: Flat (procrastination) then steep (catch-up)
- Visual representation of work pattern

### ✅ Story 12a: Course Coloring
**Validation:**
- CSE 110 assignments: Purple line segments
- MATH 20 assignments: Green line segments
- Each course gets distinct color
- Easy to see which course you worked on when

### ✅ Story 12b: Tooltips
**Validation:**
- Hover over line segment → shows assignment details
- Format: "Assignment name, X hours, Course name"
- Helps identify specific work sessions

---

## Priority Calculation Details (Story 8b)

### Formula (Based on Time Remaining vs Time Available)
```
hoursRemaining = estimatedHours - hoursLogged
daysUntilDue = (dueDate - now) / 24
expectedProgress = (now - startDate) / (dueDate - startDate)
actualProgress = hoursLogged / estimatedHours

percentBehind = (expectedProgress - actualProgress) * 100

Color:
  0-24%:  White
  25-49%: Yellow
  50-74%: Orange
  75-100%: Red
```

### Examples from Marco's Scenario

**Lab 2 on Tuesday (due in 2 days, 0% complete):**
```
expectedProgress = (2/11 - 2/10) / (2/13 - 2/10) = 1/3 = 33%
actualProgress = 0/3 = 0%
percentBehind = 33% → Yellow
```

**Lab 2 on Thursday morning (due tonight, 0% complete):**
```
expectedProgress = (2/13 - 2/10) / (2/13 - 2/10) = 100%
actualProgress = 0/3 = 0%
percentBehind = 100% → Red
```

---

## Complementary to Sarah's Scenario

| Aspect | Sarah (Success) | Marco (Struggle) |
|--------|-----------------|------------------|
| **Pattern** | Steady work, on-time completion | Procrastination, late submission |
| **Colors** | Mostly white, brief yellow | White → Yellow → Orange → Red |
| **Series** | Not tested | ✅ Auto-start tested |
| **Late policy** | Not tested | ✅ Grace period tested |
| **Dashboard** | Always shows all | ✅ Filters to show only behind |
| **Study status** | Always on track | ✅ On Track → Yellow → Orange → Red |
| **Chart pattern** | Smooth slope | Flat then steep (procrastination) |
| **Outcome** | Success | Recovery (lesson learned) |

Together, these scenarios provide **complete coverage** of all MS1 user stories!
