# Max flow with Edmonds-Karp
 
A Java program that finds the maximum flow through a network, using the Edmonds-Karp method. It has one known error, explained [at the end](#the-error).
 
## The coursework
 
I wrote this in 2025 for the Algorithms module in the second year of my Computer Science degree. The task was to choose an algorithm for the maximum flow problem, implement it in Java or C++, and analyse how its running time grows as the networks get bigger.
 
I chose Edmonds-Karp, and stored the network in plain arrays instead of objects to save memory and time. I then timed it on networks of increasing size, up to 262,146 points.
 
## The maximum flow problem
 
Imagine a water tank, and you want to get as much water as possible to your house every minute. The water travels through a network of pipes, and each pipe can only carry a certain amount. The maximum flow problem is simply asking for the most water you can deliver at once without overloading any pipe.
 
## What is Edmonds-Karp?
 
Edmonds-Karp is a method for solving the maximum flow problem, published by Jack Edmonds and Richard Karp in 1972. It is a version of an older method called Ford-Fulkerson.
 
Ford-Fulkerson has a simple idea: keep finding routes that still have room, and send water along them until there are none left. It doesn't say *how* to find each route, and a poor choice can make it very slow.
 
Edmonds-Karp settles that by always taking the route with the fewest pipes, found with breadth-first search. This puts a limit on how long it can take: at most in proportion to V × E², where V is the number of points and E is the number of pipes. The limit doesn't depend on how much the pipes can carry.
 
## How Edmonds-Karp works
 
1. **Find the shortest route** from the start to the finish, using only pipes that still have room.
2. **Find the tightest pipe** on that route. It limits how much the whole route can carry.
3. **Send that much water,** and take it away from the room left in every pipe on the route.
4. **Add the same amount of room in the opposite direction.** These are called reverse edges, and they let a later route cancel an earlier choice.
5. **Repeat** until there is no route left. The total sent is the maximum flow.
 
## How my program does it
 
1. **Search.** It looks for a route from the start to the finish using breadth-first search. It checks all the points one step from the start, then all the points two steps away, and so on. It only uses pipes that still have room, and it stops as soon as it reaches the finish, so the route it finds has the fewest possible pipes. While searching, it notes how it reached each point.
2. **Trace.** It uses those notes to trace the route backwards from the finish to the start. As it goes, it looks for the pipe with the least room left, because that pipe limits how much the whole route can carry.
3. **Update.** It goes back along the same route and takes that amount away from the remaining room in every pipe. It adds the amount to a running total and prints the route. This is why the output shows routes back to front, such as `5 <- 4 <- 0`.
4. **Repeat.** It repeats these steps until it can no longer find a route to the finish. The running total is then given as the maximum flow. Finally, it shows how long this took and saves the answer to a results file.
 
Each point has an array of the pipes leaving it, and each pipe is just two numbers: where it goes and how much room it has left.
 
### How long it takes
 
These are some of the timings from my coursework report:
 
| Points | Time |
|---:|---:|
| 1,026 | 0.02 s |
| 16,386 | 2.85 s |
| 65,538 | 62 s |
| 262,146 | 1,683 s |
 
The time grows much faster than the network does. From 16,386 to 262,146 points, the network is 16 times bigger but takes about 590 times longer.
 
## Run it
 
You need Java 17 or newer.
 
```bash
git clone https://github.com/licheran/max-flow.git
cd max-flow
javac -d out *.java
java -cp out MaxFlowFinder wrong-answer.txt   # the example below
java -cp out MaxFlowFinder textbook.txt       # a network it gets right (23)
java -cp out CheckAnswers                     # the 20,000 random networks
```
 
Networks are read from the `file` folder. The first line is the number of points, then each line is one pipe: `from to capacity`. Point 0 is the start and the last point is the finish.
 
`MaxFlowFinder.java` is my original program, unchanged. `CheckAnswers.java` was added later with help from Claude Code.
 
## The error
 
My program leaves out step 4 of Edmonds-Karp. It takes room away from the pipes it uses, but never adds the reverse edges. On some networks, that makes the answer too small.
 
In this network every pipe carries 1. My program answers 1, but the correct answer is 2.
 
```mermaid
flowchart LR
  0((0<br/>start)) --> 1((1)) --> 2((2)) --> 7((7<br/>finish))
  1 --> 3((3)) --> 4((4)) --> 7
  0 --> 5((5)) --> 6((6)) --> 2
```
 
My program takes the shortest route first, which is `0->1->2->7`. Since every pipe carries only 1, this completely fills the pipes `0->1`, `1->2` and `2->7`. That one choice blocks both of the other routes:
 
- `0->1->3->4->7` needs the pipe `0->1`, which is now full.
- `0->5->6->2->7` needs the pipe `2->7`, which is also full.
 
The program finds no other way to the finish, so it stops and reports 1.
 
The answer is 2 because those two longer routes don't share any pipes with each other. If the program used them and left the short route alone, each one would deliver 1. The mistake was sending water through the pipe `1->2`, and the program has no way to take that decision back.
 
### What would fix it
 
The missing piece is reverse edges. With them, the program would still pick `0->1->2->7` first. It would then find a second route, `0->5->6->2->1->3->4->7`.
 
The step from 2 back to 1 isn't a real pipe running backwards. It means "cancel the water that was going from 1 to 2". After that cancellation, the water arriving at point 2 from point 6 goes on to 7. The water at point 1, which no longer goes to 2, goes through 3 and 4 to 7 instead. We end up with the two separate routes and a total of 2.
 
### What I learned about testing
 
Passing lots of tests doesn't prove your code is right, and the kind of test matters more than the number. On 20,000 small random networks, this program is wrong on only 3.
 