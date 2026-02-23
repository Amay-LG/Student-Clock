# End-to-End Scenario: Sarah Plans Her Week

## Scenario of Success

**Date:** Monday, February 17, 2026, 9:00 AM

Sarah is a student taking three courses: CSE 110, MATH 180, and COGS 108. She opens Student Clock for the first time this quarter and decides to get organized.

### Step 1: Set Up Weekly Study Hours (Story 1)
Sarah commits to studying 25 hours per week. She goes to Settings and sets her weekly hours to 25. The dashboard now shows "Study Hours Left: 25:00" in HH:MM format.

### Step 2: Create Courses (Story 5)
Sarah creates three course entries:
- CSE 110 (Software Engineering)
- MATH 180 (Calculus)
- COGS 108 (Data Science)

### Step 3: Add Assignments (Stories 2, 5)
Sarah adds assignments for the week:

**CSE 110:**
- Lab 3: Start date 2/17, Due 2/21 (Friday) at 11:59 PM, Estimated 4 hours
- Project Milestone 1: Start date 2/17, Due 2/23 (Sunday) at 11:59 PM, Estimated 8 hours

**MATH 180:**
- Homework 5: Start date 2/17, Due 2/20 (Thursday) at 11:59 PM, Estimated 3 hours

**COGS 108:**
- Reading Quiz: Start date 2/17, Due 2/18 (Tuesday) at 11:59 PM, Estimated 2 hours
- Research Proposal: Start date 2/17, Due 2/24 (Monday) at 11:59 PM, Estimated 6 hours

**Total: 23 hours of work planned**

### Step 4: Check Dashboard (Story 8a, 8b)
Sarah checks the Priority View (Dashboard). All assignments show in priority order. Since it's Monday morning and she hasn't started anything yet:
- Reading Quiz shows **yellow** (due tomorrow, 0% complete)
- Lab 3 shows **white** (due Friday, not behind yet)
- All others show **white**

### Step 5: Start Working - Tuesday Morning (Story 3, 4)
**Tuesday, February 18, 2026, 10:00 AM**

Sarah realizes she forgot about the Reading Quiz due tonight! She logs 2 hours of work:
- Start: 10:00 AM
- End: 12:00 PM
- Duration: 2 hours (120 minutes)

She marks the Reading Quiz as complete. It disappears from the Priority View.

Study Hours Remaining: 23:00 (25 - 2 = 23 hours left this week)

### Step 6: Wednesday Progress Check (Story 10)
**Wednesday, February 19, 2026, 2:00 PM**

Sarah has been busy and hasn't worked on anything else. She checks the Dashboard:
- Homework 5 shows **orange** (due tomorrow, 0% complete, 50% behind schedule)
- Lab 3 shows **yellow** (due in 2 days, 0% complete, ~25% behind)
- Study Status: **Orange** (she's behind overall)

### Step 7: Catch Up - Thursday (Story 3)
**Thursday, February 20, 2026**

Sarah works hard:
- 9:00 AM - 12:00 PM: Works on Homework 5 (3 hours)
- 2:00 PM - 5:00 PM: Works on Lab 3 (3 hours)

She marks both as complete.

Study Hours Remaining: 17:00 (23 - 6 = 17 hours left this week)

Dashboard now shows:
- Project Milestone 1: **white** (due Sunday, 0 of 8 hours done, on track)
- Research Proposal: **white** (due next Monday, on track)

### Step 8: View All Assignments (Story 9)
Sarah clicks "Show Open" to see the Full View. She sees:
- **CSE 110** (collapsible section)
  - ✓ Lab 3 (completed)
  - Project Milestone 1 (0/8 hours, white)
- **MATH 180** (collapsible section)
  - ✓ Homework 5 (completed)
- **COGS 108** (collapsible section)
  - ✓ Reading Quiz (completed)
  - Research Proposal (0/6 hours, white)

### Step 9: Big Picture Chart (Story 11)
Sarah clicks "Big Picture" to see her burn down chart. The chart shows:
- X-axis: Dates from 2/17 to 2/24
- Y-axis: Hours remaining
- Ideal progression line: starts at 23 hours on 2/17, slopes down to 0 on 2/24
- Actual progression line:
  - Flat from 2/17-2/18 (no work)
  - Drops by 2 hours on 2/18 (Reading Quiz)
  - Flat from 2/18-2/20
  - Drops by 6 hours on 2/20 (Homework + Lab)
  - Currently at 17 hours remaining

Sarah can see she fell behind early in the week but caught up on Thursday.

### Step 10: Weekend Work (Story 3, 13)
**Saturday, February 22, 2026**

Sarah works on her project:
- 10:00 AM - 2:00 PM: Project Milestone 1 (4 hours)
- 3:00 PM - 7:00 PM: Project Milestone 1 (4 hours)

She marks Project Milestone 1 as complete (8 hours total).

**Sunday, February 23, 2026**

Sarah closes Student Clock and reopens it. **All her data is still there** (Story 13: Persistence).

Study Hours Remaining: 09:00 (17 - 8 = 9 hours left this week)

She starts the Research Proposal:
- 1:00 PM - 4:00 PM: Research Proposal (3 hours)

Study Hours Remaining: 06:00

### Outcome
Sarah successfully managed her week using Student Clock:
- ✅ Completed 3 assignments on time (Reading Quiz, Homework 5, Lab 3, Project Milestone 1)
- ✅ Made progress on Research Proposal (3 of 6 hours)
- ✅ Used 19 of 25 weekly study hours
- ✅ Avoided last-minute cramming by seeing color-coded warnings
- ✅ Tracked her progress visually with the burn down chart

---

## User Stories Exercised

1. ✅ Story 1: Weekly study hours countdown (HH:MM format)
2. ✅ Story 2: Assignment tracking (single assignments)
3. ✅ Story 3: Progress tracking (logging work time)
4. ✅ Story 4: Track progress across all assignments
5. ✅ Story 5: Assignments organized by course
6. ✅ Story 8a: Focused "behind" display (Dashboard)
7. ✅ Story 8b: Color highlighting (white/yellow/orange based on % behind)
8. ✅ Story 9: Show all open assignments (Full View)
9. ✅ Story 10: Overall study status
10. ✅ Story 11: Big Picture chart
11. ✅ Story 13: Persistence across app restarts

---

## Expected Behavior Summary

### Priority Calculation (Story 4, 8b)
- **0-24% behind**: White
- **25-49% behind**: Yellow
- **50-74% behind**: Orange
- **75-100% behind**: Red

### Study Hours Calculation (Story 1)
- Weekly commitment: 25:00
- Monday start: 25:00
- After Tuesday (2 hrs): 23:00
- After Thursday (6 more hrs): 17:00
- After Saturday (8 more hrs): 09:00
- After Sunday (3 more hrs): 06:00

### Dashboard Display (Story 8a)
- Shows assignments sorted by priority/urgency
- Only shows assignments that need attention (behind or due soon)
- Completed assignments disappear

### Full View (Story 9)
- Shows all open assignments
- Organized by course (collapsible sections)
- Shows completed assignments with checkmark

### Burn Down Chart (Story 11)
- X-axis: Date range from earliest start to latest due date
- Y-axis: Hours remaining
- Two lines: Ideal vs Actual progression
- Updates as work is logged
