#include <stdio.h>
#include <string.h>
#include <stdlib.h>
#include <stdbool.h>

#define MAX_QUEUE_SIZE 50000

typedef struct {
    int data;
    struct Node *next;
} Node;

Node *createNode(int data) {
    Node *temp = (Node *) malloc(sizeof(Node));
    temp->data = data;
    temp->next = NULL;
    return temp;
}

int size(Node *head) {
    int size = 0;
    Node *temp = head;
    if (temp != NULL) {
        while (temp != NULL) {
            temp = temp->next;
            size++;
        }
    }
    return size;
}

void addFront(Node **head, int data) {
    if (size(*head) == MAX_QUEUE_SIZE) {
        printf("No more space :(\n");
        return;
    }
    Node *temp = createNode(data);
    if (head == NULL) {
        *head = temp;
    } else {
        temp->next = *head;
        *head = temp;
    }
}

void addEnd(Node **head, int data) {
    if (size(*head) == MAX_QUEUE_SIZE) {
        printf("No more space :(\n");
        return;
    }
    Node *temp = createNode(data);
    if (*head == NULL) {
        *head = temp;
    } else {
        Node *current = *head;
        while (current->next != NULL) {
            current = current->next;
        }
        current->next = temp;
    }
}

void reverse(Node **head) {
    if (size(*head) == 0 || size(*head) == 1) { return; }
    Node *prev = NULL;
    Node *current = *head;
    Node *next = NULL;
    while (current != NULL) {
        next = current->next;
        current->next = prev;
        prev = current;
        current = next;
    }
    *head = prev;
}

void deleteFront(Node **head) {
    Node *temp = NULL;
    temp = *head;
    if (size(*head) == 1) {
        *head = NULL;
    } else {
        *head = temp->next;
    }
    printf("%d\n",temp->data);
    free(temp);
}

void deleteEnd(Node **head) {
    Node *temp = NULL;
    temp = *head;
    if (size(*head) == 1) {
        *head = NULL;
    } else {
        Node *current = *head;
        Node *nextCurr = current->next;
        while (nextCurr->next != NULL) {
            current = current->next;
            nextCurr = nextCurr->next;
        }
        current->next = NULL;
        temp = nextCurr;
    }
    printf("%d\n", temp->data);
    free(temp);
}

void back(Node **head) {
    if (size(*head) == 0) {
        printf("No job :)\n");
    } else {
        deleteEnd(head);
    }
}

void front(Node **head) {
    if (size(*head) == 0) {
        printf("No job :)\n");
    } else {
        deleteFront(head);
    }
}

void printList(Node *head) {
    Node *temp = head;
    while (temp != NULL) {
        printf("%d\t", temp->data);
        temp = temp->next;
    }
    printf("\n");
}


void processOnInputs(Node **head) {
    int requests = 0;
    char input[256] ;
    char *tokenize = NULL;

    scanf("%d", &requests);
    getchar();
    for (int i = 0; i <requests ; i++) {
        gets(input);
        if (input[0] == 'b'){
            back(head);
        } else if (input[0] == 'f'){
            front(head);
        } else if (input[0] == 'r'){
            reverse(head);
        } else{
            tokenize = strtok(input," ");
            if (tokenize[0] == 't'){
                addFront(head,atoi(strtok(NULL, " ")));
            } else if (tokenize[0] == 'p'){
                addEnd(head , atoi(strtok(NULL , " ")));
            }
        }
    }
}

int main() {
    Node *head = NULL;
    processOnInputs(&head);
}
