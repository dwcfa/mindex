### Task 1 number of reports.   
My first thought was to do this as a Graph query in MongoDB itself to pull back the whole structure. I was pretty sure MongoDB could do this and it can.  However, the in memory version does not support this.

I wrote it using recursion initially and then I refactored to use a queue.  I am good with adding getReportingStructure to EmployeeService but, I could see an argument for making it a different service.

### Task 2 Compensation
This is clearly a different service. The task did not call for a delete or update call.   I believe this to be intentional as we would not want a way to delete or update a record like this, only create new to preserve history.  I did an additional history read so I have 3 REST calls total.

### General thoughts. 
I prefer to map response objects to return in the controllers over returning a data object.  I did not do this in CompensationController as I also think the app should not do something one way in one place and another way in a different place.   i.e., if I did this for CompensationController then I would also redo EmployeeController to do the same thing.  The tests given are really integration tests, not unit tests.  I repeated the same pattern for the sake of time, but I would likely do unit tests and integration tests. 

### REST Calls

**Get Reporting Structure:**
```
GET /employee/{employeeId}/reporting-structure
```

**Create Compensation:**
```
POST /compensation
Body: {"employeeId": "...", "salary": 100000, "effectiveDate": "2025-01-01"}
```

**Get Current Compensation:**
```
GET /compensation/{employeeId}
```

**Get Compensation History:**
```
GET /compensation/{employeeId}/history
```
