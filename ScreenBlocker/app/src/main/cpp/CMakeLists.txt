cmake_minimum_required(VERSION 3.22.1)
project(blocker)

add_library(blocker SHARED blocker.cpp)
find_library(log-lib log)
target_link_libraries(blocker ${log-lib})
