#include <ctype.h>
#include <errno.h>
#include <limits.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#define MAX_QUEUE_SIZE 50000

typedef struct Node {
    int data;
    struct Node *previous;
    struct Node *next;
} Node;

typedef struct {
    Node *first;
    Node *last;
    size_t size;
    int reversed;
} Deque;

static int parse_integer(const char *text, int *result) {
    char *end;
    errno = 0;
    long value = strtol(text, &end, 10);
    if (text == end || errno == ERANGE || value < INT_MIN || value > INT_MAX) {
        return 0;
    }
    while (isspace((unsigned char)*end)) {
        end++;
    }
    if (*end != '\0') {
        return 0;
    }
    *result = (int)value;
    return 1;
}

static int add(Deque *deque, int data, int at_front) {
    if (deque->size == MAX_QUEUE_SIZE) {
        puts("No more space :(");
        return 1;
    }
    Node *node = malloc(sizeof *node);
    if (node == NULL) {
        fputs("Could not allocate a queue entry.\n", stderr);
        return 0;
    }
    *node = (Node){.data = data};
    if (deque->size == 0) {
        deque->first = node;
        deque->last = node;
    } else if (at_front != deque->reversed) {
        node->next = deque->first;
        deque->first->previous = node;
        deque->first = node;
    } else {
        node->previous = deque->last;
        deque->last->next = node;
        deque->last = node;
    }
    deque->size++;
    return 1;
}

static void take(Deque *deque, int from_front) {
    Node *node = from_front != deque->reversed ? deque->first : deque->last;
    if (node == NULL) {
        puts("No job :)");
        return;
    }
    if (node->previous == NULL) {
        deque->first = node->next;
    } else {
        node->previous->next = node->next;
    }
    if (node->next == NULL) {
        deque->last = node->previous;
    } else {
        node->next->previous = node->previous;
    }
    printf("%d\n", node->data);
    free(node);
    deque->size--;
}

static int handle_command(Deque *deque, char *line) {
    char *command = strtok(line, " \t\r\n");
    if (command == NULL) {
        return 0;
    }
    switch (command[0]) {
        case 'b': take(deque, 0); return 1;
        case 'f': take(deque, 1); return 1;
        case 'r': deque->reversed = !deque->reversed; return 1;
        case 't':
        case 'p': {
            int data;
            char *value = strtok(NULL, "\r\n");
            return value != NULL && parse_integer(value, &data) &&
                   add(deque, data, command[0] == 't');
        }
        default: return 0;
    }
}

int main(void) {
    Deque deque = {0};
    char line[256];
    int requests;
    if (fgets(line, sizeof line, stdin) == NULL || !parse_integer(line, &requests) || requests < 0) {
        fputs("Enter a nonnegative command count.\n", stderr);
        return EXIT_FAILURE;
    }
    int status = EXIT_SUCCESS;
    for (int i = 0; i < requests; i++) {
        if (fgets(line, sizeof line, stdin) == NULL ||
            (strchr(line, '\n') == NULL && !feof(stdin)) ||
            !handle_command(&deque, line)) {
            fprintf(stderr, "Invalid or missing command at line %d.\n", i + 2);
            status = EXIT_FAILURE;
            break;
        }
    }
    Node *node = deque.first;
    while (node != NULL) {
        Node *next = node->next;
        free(node);
        node = next;
    }
    return status;
}
