## SportsTracker

SportsTracker is an application for people who want to track their sporting
activities. It is not bound to a specific kind of sport, the user can create
categories for all sport types such as cycling, running, swimming or tennis.

The main advantage is a good overview of your activities, you can easily create
diagrams and statistics for specific time ranges and sport types. In the 
calendar you can also track your body weight or create note entries, e.g. the
training plan or upcoming sport events.

All the application data is stored in a SQLite database. So it is easy to 
access them with database tools or to implement importers and exporters for 
other apps. Users with SQL experience can also create easily custom statistics
by using an SQLite database browser application.

Users of sport watches or other tracking devices with a computer interface
can import the recorded activity files and evaluate the diagrams and tracks
with the integrated ActivityViewer application.

Garmin device users can import activities from their Garmin Connect account.
And they can open SportsTracker activities in Garmin Connect (web browser) for
viewing further details. 


## Links

* SportsTracker website: https://www.saring.de/sportstracker/
* GitHub project site: https://github.com/ssaring/sportstracker/
    * provides [release downloads](https://github.com/ssaring/sportstracker/releases), source code management, an [issue tracker](https://github.com/ssaring/sportstracker/issues) and pull request processing
* Continuous Integration: [![SportsTracker CI](https://github.com/ssaring/sportstracker/actions/workflows/sportstracker-ci.yml/badge.svg?branch=master)](https://github.com/ssaring/sportstracker/actions/workflows/sportstracker-ci.yml)
* SportsTracker documentation: [README.txt](sportstracker/docs/README.txt)
* SportsTracker license: [GPL v2](sportstracker/docs/LICENSE.txt)
