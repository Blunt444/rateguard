# RateGuard
RateGuard is a Java-based application using **PicoCli** for parsing the commands.
The application showcases how a rate limiter works.
It has two approaches: **Token Bucket** and **Sliding Window**.

# Prerequisites
- Java 21
- Maven
- Redis

**Note: For easier access to Redis use Docker desktop**

# About the approaches

## Token Bucket Limiter
Token bucket limiter works by defining how many requests a client can make and how many to refill per second so the client can continue
requesting.

Capacity: How many tokens the bucket can hold, each request uses one.
Refill Per Second: How many tokens are added back to the bucket each second.

The Bucket never holds more than its capacity.
Good for memory and time constraints.

## Sliding Window Limiter
Sliding Window limiter works by defining a limit and a window period in milliseconds.
Whenever a client makes a request it stores the request in the client's dedicated set with current unix time.

The request only expires when it lived for window period + 1 milliseconds.

You can't make any request if the sliding window has request equals to limit.

Good for controlling burst.
Memory and time usage is high

# Commands and their use
Type these commands at the rateguard> prompt, not in your normal terminal
**Note: Create your desired Limiter using the commands below before running the check for it** 

## Create a Token Bucket Limiter
```bash
tbl create -c <x> -r <y>
```
- -c means the capacity of the bucket.
- -r means how many tokens needed to be filled back in the bucket(allows **Decimal values**).

## Check client with Token Bucket Limiter
```bash
tbl check -i <clientId>
```
- -i means the id of the client.

## Create a Sliding Window Limiter
```bash
swl create -l <l> -w <window period in milliseconds>
```
- -l is the limit per window period
- -w is the window period in milliseconds

## Check client with Sliding Window Limiter
```bash
swl check -i <clientId>
```
- -i means the id of the client

## Exiting the application
```bash
exit
```
```bash
quit
```
Use either of these commands to exit.

# Zine
*Need to add zine*

# Setup and running the application
1. Clone the repo
```bash
git clone https://github.com/Blunt444/rateguard.git
```
2. Navigate to the root of the application where pom.xml, readme.md are located
3. Open a terminal and run the following commands
```bash
docker run -d --name redis -p 6379:6379 redis:7
mvn compile exec:java
```

# Photos from live run
![demo 1](images/demo1.png)
![demo 2](images/demo2.png)

The pdf version of the zine is available in **/images**

# License
This project is licensed under the MIT License. See the [LICENSE](LICENSE) file.

# Limitation
1. redis host and port are hardcoded to localhost:6379