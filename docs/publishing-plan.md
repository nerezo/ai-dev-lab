# Publishing plan: video course on YouTube, Udemy and LinkedIn Learning

How to turn this training into a short video series and publish it. Platform rules were checked on **2026-12-29**. They change often, so re-read the linked source before each step that depends on one.

Claims marked **(unconfirmed)** come from a third-party page or a forum answer, because the official page could not be read. Step 1 confirms them.

## Recommendation

Do not upload the same course to all three platforms. Their rules conflict, so make three products from one set of material:

| Platform | Product | Price | Role |
| --- | --- | --- | --- |
| YouTube | Pilot series: 6 short episodes, one idea each | Free | Audience, feedback, proof that you can teach |
| Udemy | Full hands-on course: all modules, labs, quizzes, solutions | Paid, outside the subscription catalog | Main product |
| LinkedIn Learning | A new, narrower course, made with their team | They pay you | Optional; depends on being accepted |

Order: pilot on YouTube, then Udemy. Pitch LinkedIn Learning in parallel, with a topic you have not published.

## Where the rules conflict

| Combination | Allowed? | Why |
| --- | --- | --- |
| Same course free on YouTube and paid on Udemy | No, treat as a conflict | A course sold on Udemy should not be cheaper elsewhere **(unconfirmed)** [[1]](#sources) |
| Free pilot on YouTube, larger paid course on Udemy | Yes, on our reading | They are different products. Do not upload the paid lectures to YouTube |
| Same short course free on both | Yes, on our reading | Same price on both. A free Udemy course is limited to 2 hours of video and has no certificate or Q&A [[2]](#sources) |
| Udemy Business / subscription catalog plus YouTube or LinkedIn Learning | No | Joining requires exclusivity: no competing on-demand content elsewhere, for up to 12 months after you leave [[3]](#sources). Your own website is exempt [[4]](#sources) |
| Course already on YouTube, offered to LinkedIn Learning | No | They do not accept content that is publicly available **(unconfirmed)** [[5]](#sources) |
| Same course on Udemy and LinkedIn Learning | Assume no | Their public page does not mention exclusivity [[6]](#sources). The contract decides |

## Platform facts

### YouTube

- Anyone can upload. A playlist can become a **Course** in YouTube Studio (desktop) if it has at least 3 videos, teaches something, has no age-restricted content, and uses only your own channel's videos. Up to 5 PDF files can be attached per video [[7]](#sources).
- Ad revenue is a distant goal. From **February 1, 2027** new channels need 1,000 subscribers plus 8,000 watch hours in 365 days (4,000 before that date), or 20M Shorts views in 90 days. Fan funding opens at 500 subscribers plus 3,000 watch hours or 3M Shorts views [[8]](#sources).
- Using AI for scripts, outlines or thumbnails needs no disclosure. Realistic synthetic scenes do [[9]](#sources).

### Udemy

- Open marketplace; every course passes a quality review. Checklist: at least 30 minutes of video, at least 5 lectures, 720p or 1080p [[10]](#sources), landscape picture, and audio in both channels and in sync. A test video service gives feedback before you record everything [[11]](#sources).
- **AI disclosure applies to this course.** Instructors must state in the course description whether AI was used in the content or its creation; new courses need this at review [[12]](#sources). Entirely AI-generated courses are not accepted **(unconfirmed)** [[13]](#sources). The lesson texts here were drafted with AI, so disclose it, and make the videos clearly yours: your voice, your screen, your judgement.
- Your share is 37% of a marketplace sale [[14]](#sources) and 97% when the buyer uses your own coupon or referral link **(unconfirmed)** [[15]](#sources). The subscription pool is 15% since January 2026 [[14]](#sources).
- Do not start the title with someone else's trademark; adding "unofficial" helps [[16]](#sources).
- Udemy merged with Coursera on May 11, 2026. Publishing workflows, terms and revenue share were announced as unchanged, with no integration date [[17]](#sources). Check again before you publish.

### LinkedIn Learning

- You cannot upload a course. You apply, and they contact you only if there is a fit [[6]](#sources).
- The [application form](https://business.linkedin.com/learn/instructors) asks for your LinkedIn profile and follower range, teaching language (English is accepted; Turkish is not on the list), expertise, a course title with 3-5 learning objectives, your motivation, and a link to a **1-2 minute teaching sample** [[6]](#sources).
- If accepted, you work with their producers and editors. One instructor describes a sample video, table of contents, reviewed scripts of 400-500 words per video, then remote recording with equipment they supplied (2022-23) [[18]](#sources).
- Pay is an advance against royalties. One instructor reports a 10-15% royalty rate and about 23 months to earn out the first advance [[19]](#sources).

## Step by step

### Phase 0: Decide and clear the ground

- [ ] **1. Confirm the rules.** Signed in as a Udemy instructor, read the Instructor Terms, Promotions Policy and "Course material and price" rules. Email policy@udemy.com: "May I publish a free 6-episode series on YouTube and sell a longer course on the same topic here?" Keep the reply.
- [ ] **2. Check your employment contract** for side work and intellectual property clauses. Get written permission if it is needed.
- [ ] **3. Finish the training first:** Modules 8 and 9 and the capstone. Then write the beginner Module 1, which Lesson 0 currently absorbs.
- [ ] **4. Choose a title** that leads with the skill, not the product. Example: *Harness Engineering for Java Developers: an unofficial, hands-on course with Claude Code*. Do not use Anthropic logos or suggest endorsement [[20]](#sources).

**Done when:** you have Udemy's answer, no contract obstacle, and a title.

### Phase 1: Prepare the material

- [ ] **5. Bring every lesson to `status: ready`.** Re-run each lab from a fresh clone and update `tested_with`.
- [ ] **6. Create a separate public companion repo** with labs, starter code and solutions. Do not make this one public: its history and pull requests hold working notes. Copy the files without history, remove instructor notes, scan for secrets, and add a license.
- [ ] **7. Write one script per episode:** the problem, the demo, the result, one takeaway. Rewrite it in your own words, because reading a lesson aloud sounds flat.

**Done when:** someone else can finish a lab using only the public repo.

### Phase 2: Record the pilot

Proposed episodes, 6-10 minutes each. Together they also exceed Udemy's 30-minute, 5-lecture minimum.

| # | Episode | Source | Demo |
| --- | --- | --- | --- |
| 1 | What a harness is, and why the model is not enough | Module 0 | Audit a real setup |
| 2 | Same task, better context | Module 2 | Lab 2 score before and after `CLAUDE.md` |
| 3 | Rules the agent cannot forget | Module 3 | A hook rejects bad code live |
| 4 | Teach it once: skills and subagents | Module 4 | Scaffold a module, then review it |
| 5 | MCP and prompt injection | Module 5 | The canary test |
| 6 | Catching AI mistakes in CI | Module 7 | A bad pull request fails the build |

- [ ] **8. Set up once.** Good microphone, quiet room, 1080p landscape. Record in a separate OS user account with clean settings, no notifications, a large terminal font, and no real keys, email or work repositories on screen.
- [ ] **9. Record episode 2 first, as a test.** It has the clearest before-and-after result. Send it to Udemy's test video service and to two or three developers.
- [ ] **10. Fix what they report,** then record the rest. Speed up or cut agent waiting time, and keep a clean recording of every live demo, because agent output varies between runs.
- [ ] **11. Edit, then correct the English captions by hand.** Automatic captions get technical terms wrong.

**Done when:** six episodes are edited and captioned, and you know how many hours one episode really takes.

### Phase 3: Pitch LinkedIn Learning

Do this before you publish anything that overlaps with the pitch.

- [ ] **12. Pick a separate topic,** for example *Reviewing AI-Generated Code: guardrails for engineering teams*. Vendor-neutral and aimed at teams, it overlaps little with the other two products.
- [ ] **13. Record a new 1-2 minute sample,** follow the sample guidelines linked from the form, and apply.
- [ ] **14. Do not wait for an answer.** If they accept, check the contract for exclusivity, non-compete, ownership and reuse of your existing videos before you sign.

**Done when:** the application is sent.

### Phase 4: Launch on YouTube

- [ ] **15. Create the channel,** turn on 2-step verification, and prepare a consistent thumbnail style.
- [ ] **16. Publish two episodes at launch, then one a week.** Group them as a Course in YouTube Studio. Link the companion repo and add chapters in every description.
- [ ] **17. Share each episode as a LinkedIn post** showing one concrete result. This also builds the profile that LinkedIn Learning looks at.
- [ ] **18. Collect questions and drop-off points.** They decide what the paid course explains better.

**Done when:** all six episodes are live and you have reviewed four weeks of data.

**Go or no-go:** continue to Udemy if viewers finish episodes, ask for more, or do the labs. If not, change the format before recording hours of video.

### Phase 5: Launch on Udemy

- [ ] **19. Record the full course as new lectures:** complete labs, solutions, quizzes and the capstone. Reuse the pilot's ideas, not its files.
- [ ] **20. Fill in the course page:** outcomes, prerequisites (Java 21, a Claude Code account and its cost), the AI disclosure, and "not affiliated with Anthropic".
- [ ] **21. Stay out of the subscription catalog** (Udemy Business) while you have related content on YouTube or LinkedIn Learning. Also decide on the Instructor GenAI program: you are opted in by default and can leave only in set windows **(unconfirmed)** [[15]](#sources).
- [ ] **22. Set up payout and tax details,** and ask a tax adviser how to declare the income. This plan did not research tax.
- [ ] **23. Submit for review, fix the feedback, publish.** Put your own coupon link under the YouTube videos, since those sales pay the higher share. Do not link from Udemy lectures to paid offers elsewhere **(unconfirmed)** [[15]](#sources).

**Done when:** the course is live and the first ten students have been asked for feedback.

### Phase 6: Maintain

- [ ] **24. Every quarter,** re-run the labs on the current tool versions and update `tested_with`. Re-record only what broke, and pin a correction under affected YouTube videos.
- [ ] **25. Twice a year,** re-check the rules in this document and update the date at the top.

## Risks

| Risk | Response |
| --- | --- |
| The tool changes and videos age | Teach the idea in the video; keep commands in the repo, where they are easy to fix |
| The course looks AI-generated | Show your face or voice, real mistakes and your own opinions; disclose AI use |
| LinkedIn Learning never replies | Nothing else depends on it |
| Recording takes longer than expected | The pilot measures it before you commit to the full course |

## First three actions

1. Finish Modules 8 and 9 and the capstone.
2. Check your employment contract and send the question to Udemy (steps 1 and 2).
3. Record episode 2 as a test (step 9).

## Sources

Checked 2026-12-29. Some pages were read as stored copies from the preceding days or weeks.

1. [Udemy community: paid on Udemy, free elsewhere](https://community.udemy.com/en/discussion/160490/making-my-course-paid-in-udemy-but-free-in-other-platforms) (accepted forum answer, author not marked as staff)
2. [Udemy: Price your course](https://teach.udemy.com/publishing/price-your-course/)
3. [Udemy annual report 2025, risk factors](https://www.sec.gov/Archives/edgar/data/1607939/000160793926000034/udmy-20251231.htm)
4. [Udemy community: Udemy Business program](https://community.udemy.com/en/discussion/158815/udemy-business-program) (staff reply)
5. [Course Platforms Review: LinkedIn Learning](https://www.courseplatformsreview.com/blog/linkedin-learning/) (third party)
6. [LinkedIn Learning: Become an instructor](https://business.linkedin.com/learn/instructors)
7. [YouTube Help: Create a course](https://support.google.com/youtube/answer/15128409?hl=en)
8. [YouTube Help: Changes to the Partner Program](https://support.google.com/youtube/answer/12843009?hl=en)
9. [YouTube Help: Disclosing GenAI content](https://support.google.com/youtube/answer/14328491?hl=en&co=GENIE.Platform%3DDesktop)
10. [Udemy: Course quality checklist](https://teach.udemy.com/wp-content/uploads/2016/11/Minimum-Standards-Checklist.pdf) (2016 PDF; compare with the current checklist in your instructor account)
11. [Udemy: Before you begin recording](https://productionhub.udemy.com/learning/before-you-begin-recording)
12. [Udemy community: AI policy and disclosure](https://community.udemy.com/en/discussion/161910/ai-policy-clarification-course-quality-standards-and-new-disclosure-requirements) (staff post)
13. [Udemy community: AI voiceovers](https://community.udemy.com/en/discussion/164454/ai-generated-voiceovers-in-udemy-courses-for-narration) (comment citing Udemy's support article)
14. [Udemy: Subscription terms update](https://teach.udemy.com/enabling-investment-subscription-terms-update/) (2023 announcement of the rates through 2026)
15. [Ruzuku: Udemy pricing 2026](https://www.ruzuku.com/compare/udemy-pricing) (third party and a competitor)
16. [Udemy: Trademark guidelines for instructors](https://support.udemy.com/hc/en-us/articles/8926724282519-Trademark-Guidelines-For-Instructors)
17. [Udemy: Coursera combination FAQ](https://teach.udemy.com/udemy-coursera-combination-announcement/)
18. [DEV: Journey as a LinkedIn technical instructor](https://dev.to/kasuken/my-journey-as-linkedin-technical-instructor-14bn) (personal account)
19. [Wuraola Oyewusi: Two courses, similar royalties](https://wuraolaoyewusi.com/blog/compare-two-course-royalties) (personal account, 2026)
20. [Anthropic trademark guidelines](https://assets.claude.com/f7874b435aabdaee5f836e888b4439b9b56a934b.pdf)
