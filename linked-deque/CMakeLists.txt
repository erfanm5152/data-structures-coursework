cmake_minimum_required(VERSION 3.16)
project(linked_deque LANGUAGES C)

add_executable(linked-deque main.c)
set_target_properties(linked-deque PROPERTIES C_STANDARD 99 C_STANDARD_REQUIRED YES C_EXTENSIONS NO)
