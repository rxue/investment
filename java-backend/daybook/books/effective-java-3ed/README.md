# Chapter 1 Creating and Destroying Objects
## Item 5: Prefer dependency injection to hardwiring resources
* in the `SpellChecker` class, the `Lexicon` is a *hardwired resource* in that it is directly assigned in the field initialization line, thus lost flexibility to change and testability, e.g. difficult to mock it in such way
* normal ways of dependency injection: *constructor*, *setter*, *static factories*
* `Supplier` is a perfect fit of factories pattern
* DI can clutter up large project with thousands of dependencies => use *dependency injection framework* such as *Spring*

**OWN COMMNT**
In Spring's official documentation, it was written that Spring is an *IoC (inversion of control)* frame work, and DI is a form of *IoC*

# Chapter 2
## Item 6: Avoid creating unnecessary objects
* avoid by using *static factory methods*, e.g. `Boolean.valueOf(String)` instead of `new Boolean`
* in the code example, `String.matches` is not suitable when this is called repeatedly over thousands of times or even more since the `matches` method creates `new Pattern` each time it is called. I made this mistake and fixed it in this commit: https://github.com/rxue/investment/issues/25

## Item 10: Obey the general contract when overriding `equals`
## Item 11: Always override `hashCode` when overriding `equals` (20261202)
**Contract, adapted from the `Object` specification**
```
* When the hashCode method is invoked on an object repeatedly during an execution of an application, it must consistently return the same value, provided no information used in equals comparisons is modified. This value need not remain consistent from one execution of an application to another.
* If two objects are *equal* according to the `equals`(Object) method, then calling hashCode on the two objects must produce the same integer result.
* If two objects are unequal according to the equals(Object) method, it is not required that calling hashCode on each of the objects must produce distinct results. However, the programmer should be aware that producing distinct results for unequal objects may improve the performance of hash tables
```
Among them the key contract item (provision) is the second, i.e. *equal* objects must have equal *hash codes*

**Practical tip** (20261203)
The `Objects` class has a static method that takes an arbitrary number of objects and returns a hash code for them - `int hash(Object... values)`. But note that
> the implementation entails array creation to pass a variable number of arguments, as well as boxing and unboxing if any of the arguments are of primitive type

=>

* `Objects.hash` has bad performance
* so `Objects.hash` can be used only to scenarios where performance is not critical

# Chapter 3 Methods Common to All Objects
## Item 13: Override clone judiciously
> **A better approach to object copying is to provide a *copy constructor* or *copy factory***.

> For example, by convention all general-purpose collection implementations provide a constructor whose argument is of type Collection or Map. Interface-based copy constructors and factories, more properly known as *conversion constructors* and *conversion factories*, allow the client to choose the implementation type of the copy rather than forcing the client to accept the implementation type of the original. For example, suppose you have a HashSet, s, and you want to copy it as a TreeSet. The clone method can’t offer this functionality, but it’s easy with a conversion constructor: new TreeSet<>(s)

# Chapter 8 Methods
## Item 55: Return `optional` judiciously
**OWN TAKEAWAY**
* Throwing exception is expensive (because the entire stacktrace is captured when the exception is created)
* return `null` has to be handled carefully to avoid *NPE*

# Chapter 10 Exceptions
## Item 73: Throw exceptions appropriate to the abstraction (20261112)
> higher layers should catch lower-level exceptions and, in their place, throw exceptions that can be explained in terms of the higher-level abstraction

**buzzword**

*exception translation* > *exception chaining*


# Chapter 11 Concurrency
## Item 80 Prefer executors, tasks, and streams to threads
**Key takeaways**
- *Executor Framework* - essence: *unit of work*, i.e. the *task*, and the execution mechanism are separated
    - critical question: what is the sense of using `newSingleThreadExecutor`
        - answer: there is a *work queue* to achieve the goal of asynchronous execution on the task
    - `ExecutorService` - the essence of it is *thread pool*
        - blocking methods: `invokeAny`, `invokeAll`
        - types of pools, i.e. concrete class of `ExecutorService`
            - `Executors.newScheduledThreadPool` returns `ScheduledExecutorService`
            - `Executors.newCachedThreadPool` returns the thread pool  where **sumitted tasks are note queued but immediately handed off to a thread for execution** => use case: lightly loaded server
            - `Executors.newFixedThreadPool` => use case: heavily loaded production server
    - *tasks*
        - `Runnable` vs `Callable`
            - `Runnable` - `void run()`
            - `Callable<V>` - `V call() throws Exception`
