

Slim Abdelnadher
Ahmed Abdelfattah


Mervat Abuelkheir


CSEN401 Computer Programming


Lab


# CSEN401 Prompt Engineering Guidelines


# Introduction


Generative AI tools (GenAI) are software products that enable you to interact with an AI model
that understands natural human language, so that the model can respond to your language
interactions (questions, comments, requests). This is like having a virtual assistant that can
provide suggestions, explanations, and solutions to problems. This extends to code generation.


For your CSEN401 Object-Oriented Programming (OOP) project, GenAI tools can be a helpful
resource to brainstorm ideas, debug code, or generate snippets of code. However, to get the best
results, you need to learn how to communicate effectively with them.


# ChatGPT Overview


One of the most famous GenAI tools you probably used is ChatGPT (https://chatgpt.com/). You
create an account using your Gmail, and you can start using ChatGPT. You ask it a question, and
it responds with an answer.


An example is:


- © Mervat Abuelkheir 2025




CSEN401 Computer Programming


Lab


Slim Abdelnadher
Ahmed Abdelfattah


Mervat Abuelkheir


We just paused the generation of the answer because it will be long. The example is to illustrate
a few elements: the question (How hard is studying object-oriented programming?),
the answer, your ability to copy the answer, an icon to show a list of models, a share button, and
ChatGPT's disclaimer that it can make mistakes. The "share" button enables you to create a link
for your chat session that can be shared publicly. We will need this link as a log of your
interactions with the model to understand how you prompted the model to generate your
output.


The question part is what we call the "Prompt". The answer part is what ChatGPT generates in
response to the prompt. ChatGPT uses one of the models you see in the list revealed in the
choices (auto being the default, but you can choose 4o, 03-mini, 4o-mini, ...)1.


You can control how you write the PROMPT. This is a very important skill that the tech industry
labels "Prompt Engineering", and it is what this document is about. Understanding how you can
prompt the model will enable you to move from asking the model simple questions to performing
more complex tasks in collaboration with the model. One of these complex tasks is code
generation.


# Prompt Engineering


How do we communicate with models embedded in GenAI tools to direct their behavior into
producing correct output? We need to align the model behavior (i.e. its generated output) with
human input (i.e. question/task) and human expectations (i.e. the actual correct output). This
alignment is what prompt engineering is about.


Prompt engineering is the process of designing clear and specific instructions to guide a GenAI
tool (like ChatGPT) to produce the desired output. Think of it as giving directions to a friend: the
clearer and more specific you are, the better they can help you.


1 These models vary in how accurate they are, so you can always choose the better models, but that also
translates to how expensive they are. Do not worry about the models and just keep the default until you get
more familiar with how this new technology works.


- © Mervat Abuelkheir 2025




CSEN401 Computer Programming


Lab


Slim Abdelnadher
Ahmed Abdelfattah
Mervat Abuelkheir


For your course project, prompt engineering will help you get code snippets, explanations, and
debugging tips tailored to your design choices as well as the constraints set by the course team.


# Basic Prompt Structure


A prompt has two key elements, which are:


Instruction - a specific task for the model to perform. An instruction is a one-word command.
Examples are Write, Translate, Classify, Summarize, Generate, etc.


# Input Data/Question


Combined, the instruction and the question/data make up the task.


Example:


# Explain the concept of polymorphism.


# ChatGPT response:


Polymorphism is a key concept in object-oriented programming (OOP) that allows objects
of different classes to be treated as objects of a common superclass. It enables a single
interface to be used for different data types, making code more flexible and scalable. [...]


End of ChatGPT response


Code Example:


Generate a Java method that will take as input a student's GPA double value, truncate
it, and convert truncated value to String and return it.


# ChatGPT response 1:


public static String truncateGPA(double gpa) {
return String.valueOf((int) gpa);
}


# ChatGPT response 2:


public String truncateGPA(double gpa) {
int truncated = (int) gpa;
return Integer.toString(truncated);
}
End of ChatGPT response


- © Mervat Abuelkheir 2025




CSEN401 Computer Programming


Lab


Slim Abdelnadher
Ahmed Abdelfattah
Mervat Abuelkheir


Think about which response is better, because that is what ChatGPT asks you to decide, and it is
part of your critical thinking skills and ability to engage actively with the tool.


A more informative prompt has two additional elements that are usually considered optional,
but in programming they are key elements in the prompt. These elements are the context of the
task and any constraints that the model needs to abide by when generating the
solution/response. These elements help make the response more aligned with human
expectations. We can now combine the instruction and data/question as one element that we
call the task. Let's look at the prompt structure again:


Context - additional information/examples that can steer the model to better responses


# Context - Instruction + Input Data/Question


Constraints - conditions or restrictions the model needs to follow - simplicity, type or format of
output (e.g. table, bullet points). For example, I occasionally use "Be concise" because ChatGPT
tends to be verbose.


It is customary for some practitioners to defer the placement of the Context to be the last part
of the prompt, especially if the task is clear from the get-go or if the context is long (e.g. a full
project description). This is because we would like for the GenAI tool to focus on the task first
and have a clear goal and then establish more information as it processes the text included in the
context. The prompt structure would be:


# Context - Instruction + Input Data/Question


Constraints - conditions or restrictions the model needs to follow - simplicity, type or format of
output (e.g. table, bullet points). For example, I occasionally use "Be concise" because ChatGPT
tends to be verbose.


Context - additional information/examples that can steer the model to better responses.


In this document, we will follow the more traditional Context/Task/Constraints template. Feel
free to experiment and see if the responses to your prompt will be different.


# Example:


Context: "I'm working on a Java OOP project."


Task: "Explain the concept of encapsulation."


Constraints: "Keep the explanation simple and use one example."


- © Mervat Abuelkheir 2025




CSEN401 Computer Programming


Lab


Slim Abdelnadher
Ahmed Abdelfattah
Mervat Abuelkheir


# ChatGPT response:


Encapsulation is one of the core principles of OOP that helps protect data and restrict
direct access to it. It involves wrapping variables (fields) and methods inside a class and
controlling access using access modifiers (private, public, protected).


Example:


class Student {
private String name; // Private field
public Student(String name) {
this.name = name;
}
public String getName() {
return name;
}
public void setName(String name) {
this.name = name;
}
}
Here, the name field is private, meaning
class. Instead, we use getName() and setName()
data integrity.


// Public getter method


// Public setter method


it cannot be accessed directly from outside the
methods to control access, ensuring


End of ChatGPT response


# Code Example:


Context: "I'm creating a 'BankAccount' class in Java."


Task: "Generate a constructor for this class."


Constraints: "The constructor should initialize two attributes: 'accountNumber' and
'balance'."


# ChatGPT response:


Here's a constructor for your 'BankAccount' class:


public class BankAccount {
private String accountNumber;
private double balance;


- © Mervat Abuelkheir 2025




Slim Abdelnadher
Ahmed Abdelfattah


Mervat Abuelkheir


CSEN401 Computer Programming


Lab


public BankAccount(String accountNumber, double balance) {


this.accountNumber = accountNumber;


this.balance = balance;


}


}
This constructor initializes the 'accountNumber' and balance attributes when a new
'BankAccount' object is created.


# End of ChatGPT response


As you may have observed in the last example, providing details and specific constraints will
result in more nuanced and focused output that you can easily inspect and build upon. Let's take
that latest BankAccount class prompt and make a less detailed version of it.


# Code Example (simpler version):


Context: "I'm creating a 'BankAccount' class in Java."


Task: "Generate this class."


Constraints: "The constructor should initialize the attributes of the class."


# ChatGPT response:


Here's a simple 'BankAccount' class in Java that follows your constraints:


public class BankAccount {
private String accountHolder;
private String accountNumber;
private double balance;
// Constructor to initialize attributes
public BankAccount(String accountHolder,
double initialBalance) {
this.accountHolder = accountHolder;
this.accountNumber = accountNumber;
this.balance = initialBalance;
}
// Getter methods
public String getAccountHolder() {
return accountHolder;
}


String accountNumber,


- © Mervat Abuelkheir 2025




Slim Abdelnadher
Ahmed Abdelfattah


Mervat Abuelkheir


CSEN401 Computer Programming


Lab


public String getAccountNumber() {


return accountNumber;


}


return balance;


}


public double getBalance() {


// Method to deposit money


public void deposit(double amount) {


if (amount > 0) {


balance += amount;


}


}


// Method to withdraw money


public boolean withdraw(double amount) {


if (amount > 0 && amount <= balance) {


balance -= amount;


return true;


}


return false;


}


}
This class includes a constructor to initialize attributes, along with methods for depositing
and withdrawing money. Let me know if you need modifications!


End of ChatGPT response


You can see that the less details you provide in the prompt, the more elaborate the response will
be in order to try to cover all aspects of the solution. In this example, there may be nothing
particularly problematic with the class code, but ChatGPT may include attributes and methods
that your business case does not require. Furthermore, this is not a class working in isolation and
you will need to make it work with other classes, so you will need to check how its behavior
integrates with other classes. There are techniques and best practices that, if followed, can
guarantee more controlled and generally more correct output from GenAI tools.


# Prompt Engineering Best Practices


Suppose you ask ChatGPT a question and it generates an answer that is quite sophisticated you
may not be able to verify it is correct. Suppose you take the 'BankAccount' class previously


- © Mervat Abuelkheir 2025




CSEN401 Computer Programming


Lab


Slim Abdelnadher
Ahmed Abdelfattah
Mervat Abuelkheir


generated, plug it into your code, and it does not produce the desired output. What should you
do?


Prompting should be an iterative process - you need to experiment until you get the results you
need. Here are some techniques to improve your prompts:


<table>
 <tr>
  <th>Practice</th>
  <th>Example<br/>Type</th>
  <th>Prompt Prompt<br/>Type</th>
 </tr>
 <tr>
  <td rowspan="4">Be Specific - use clear verbs<br/>and sentences. Target specific<br/>topics and scope</td>
  <td rowspan="2">Example</td>
  <td>Poor Prompt "Explain OOP."</td>
 </tr>
 <tr>
  <td>Good "Explain the four pillars of OOP<br/>Prompt with one example for each pillar."</td>
 </tr>
 <tr>
  <td rowspan="2">Code<br/>Example</td>
  <td>Poor Prompt "Write a Java class"</td>
 </tr>
 <tr>
  <td>Good "Write a 'Student' class in Java<br/>Prompt with attributes 'name', 'age', and<br/>'grade', and include a method to<br/>display the student's details"</td>
 </tr>
 <tr>
  <td rowspan="2">Use Step-by-Step Instructions<br/>- define the steps needed to<br/>complete the task to the<br/>GenAI agent, and cue it with<br/>"Start .. then .." or give it a<br/>numbered task list.</td>
  <td>Example</td>
  <td>"Explain polymorphism in Java step by step"</td>
 </tr>
 <tr>
  <td>Code<br/>Example</td>
  <td>"Write a Java program to demonstrate method<br/>overriding. Start by creating a parent class<br/>'Animal' with a method 'sound()', then create a<br/>subclass 'Dog' that overrides 'sound()'."</td>
 </tr>
 <tr>
  <td rowspan="2">Ask for Examples - the GenAI<br/>model has examples built in<br/>that it can provide to you to<br/>clarify concepts. Use them.</td>
  <td>Example</td>
  <td>"Give me an example of inheritance in Java"</td>
 </tr>
 <tr>
  <td>Code<br/>Example</td>
  <td>"Show2 me an example of a `Car` class that inherits<br/>from a `Vehicle` class."</td>
 </tr>
 <tr>
  <td rowspan="2">Break Down Complex Tasks -<br/>if your task is big, break it into<br/>smaller subtasks, and define<br/>the instructions of the<br/>subtasks. Start with the<br/>subtasks prompts first and<br/>build up the results<br/>progressively.</td>
  <td>Example</td>
  <td>"What is abstraction? How is it different from<br/>encapsulation?"</td>
 </tr>
 <tr>
  <td>Code<br/>Example</td>
  <td>"Write a Java interface `Shape` with a method<br/>`calculateArea()`. Then create a class `Circle` that<br/>implements this interface."</td>
 </tr>
</table>


2 You don't have to use the verb "give" always. Experiment with different verbs with similar meanings to see
which gives you more concrete results.


- © Mervat Abuelkheir 2025




CSEN401 Computer Programming


Lab


Slim Abdelnadher
Ahmed Abdelfattah
Mervat Abuelkheir


Breaking down complex tasks is especially beneficial for code generation, so let's elaborate on
this technique and see how it can be executed in more detail. When you have a complex task,
and you can break it down to multiple subtasks, you can start to create a prompt for each of the
subtasks. Let's take the simple example on the table above:


"Write a Java interface `Shape` with a method `calculateArea()`. Then create a class `Circle` that
implements this interface."


ChatGPT responds to the prompt with the following code:


// Define the Shape interface


interface Shape {
double calculateArea(); // Method to calculate area
}


// Implement the Circle class
class Circle implements Shape {
private double radius;
// Constructor
public Circle(double radius) {
this.radius = radius;
}
// Implement the calculateArea method
@Override
public double calculateArea() {
return Math.PI * radius * radius;
}
// Getter for radius
public double getRadius() {
return radius;
}
// Setter for radius
public void setRadius(double radius) {
this.radius = radius;
}
}
// Example usage
class Main {


- © Mervat Abuelkheir 2025




Slim Abdelnadher
Ahmed Abdelfattah


Mervat Abuelkheir


CSEN401 Computer Programming


Lab


public static void main(String[] args) {


Circle circle = new Circle(5.0);


System.out.println("Area of the circle: " +
circle.calculateArea());
}
}


End of ChatGPT response


When the tasks become very complex, it will be difficult to trace where their parts in the response
are. It will also be challenging to define constraints specific to specific tasks. Take the Circle class
example and inspect the code. You will find that it can only work with a perfect circle with one
radius, not with an oval. This will force you as a programmer to create another class for oval or
manually tweak the code to make it more generalized and work with two radiuses, which will
force you to define more constructors and change the method implementations. If you defined
the constraints for that task related to the Circle class, things would have been easier.


You can build the prompts individually and use the output of one prompt as the context of the
next prompt, instead of including all tasks in the same prompt. This gives you more control and
allows you to define context and constraints with the level of detail most suitable for each task.
In the previous example, you can start building your code from the most basic behavior - the
interface of any geometric shape that has bounds, which will need to compute its area. You
prompt ChatGPT with this, using just basic context. For example:


Task: "Generate an interface in Java named Shape."
Constraints: "The interface has one method called calculateArea()."


# ChatGPT response:


Here's your Shape interface in Java:


public interface Shape {
double calculateArea();
}
This Shape interface defines a single method calculateArea(), which must be implemented
by any class that represents a shape.


# End of ChatGPT response


- © Mervat Abuelkheir 2025




CSEN401 Computer Programming


Lab


Slim Abdelnadher
Ahmed Abdelfattah


Mervat Abuelkheir


subtask complete, and one piece of the puzzle in place! Now we move to the next subtask,


One


which is creating the Circle class. To prompt for this, we append the interface code of the Shape
interface (subtask 1) as context for the Circle class (subtask 2). Let's see:


Context: "A Shape interface has the code public interface Shape {
double calculateArea();
}"
Task: "Generate a Circle class that implements the Shape interface."
Constraints: "The constructor should initialize the attributes of the class so that it can
draw a circle or an oval."


ChatGPT generates the following response:


public class Circle implements Shape {
private double radiusX;
private double radiusY;


// Constructor to initialize attributes for a circle or an oval


public Circle(double radiusX, double radiusY) {


this.radiusX = radiusX;


this.radiusY = radiusY;


}


// Implements the calculateArea method from Shape interface
@Override
public double calculateArea() {
return Math.PI * radiusX * radiusY;
}


// Getters for radiusX and radiusY


public double getRadiusX() {


return radiusX;


}


public double getRadiusY() {
return radiusY;
}
}


# End of ChatGPT response


- © Mervat Abuelkheir 2025




CSEN401 Computer Programming


Lab


Slim Abdelnadher
Ahmed Abdelfattah


Mervat Abuelkheir


Breaking down the big task into smaller subtasks helps reduce prompt complexity and makes it
easier for the model to tackle the task. The context still needs to be clear and relevant the task.
If the context is long, ChatGPT can get a bit lost, so if you are working in the same chat window,
you can opt to use a reference such as:
"Using the [name] method/class/interface code you generate earlier, generate ....".


# More Improvements: Roles and Reflections


There is one more element that - if added to a prompt - can make the quality of the responses
more focused. This element is the Role. A role can be defined at the beginning of the prompt to
ask the GenAI tool to act as a person with a certain level of expertise. Think of it as asking the
GenAI tool to masquerade as a professional of some sort. Let's see the template:


Act as an expert in [field].


(Also works: Pretend to be [Role], You are [Role])


Context: ...


Task: ...


Constraints: ...


# Example:


Act as cybersecurity expert3.


Context: I'm designing a secure login system.


Task: Explain best practices and provide a Java implementation.


It is not mandatory - as you may be able to recall - to include a Constraints part in the prompt.
I'll leave to you as an exercise to try the prompt and check the result.


There is one more practice you can do to improve the responses to your prompt, especially if you
are asking the GenAI tool to generate new ideas for you or analyze designs or concepts with you.
This practice is the expansion of creativity and critical thinking through Reflections. You simply
ask the GenAI tool to analyze or critically evaluate an idea you developed as an initial seed and
provide you with feedback and suggestions for improvement. Example phrasing of such
reflections can be represented in the following templates:


# Example - Basic evaluation:


3 Can be written formally as Role: Cybersecurity expert.


- © Mervat Abuelkheir 2025




CSEN401 Computer Programming


Lab


Slim Abdelnadher
Ahmed Abdelfattah


Mervat Abuelkheir


Act as an expert in [field].


Task: Critically evaluate my initial idea.


Constraints: Provide feedback and ask me questions based on it.


Context: [Your idea if it cannot be summed up in a simple sentence in the task section.]


# Example - Analytical:


Act as an expert in [field].


Task: Analyze my initial solution for possible biases. Then suggest ways to address those
biases if they exist. How can these changes improve the inclusivity and effectiveness of
my solution?


Context: [Your solution.]


# Example - Assessment:


Act as an expert in [field].


Task: Evaluate the feasibility of my proposed solution in different scenarios, including
best-case, worst-case, and most likely outcomes. How can the solution be adjusted to
handle these scenarios more effectively?


Context: [Your solution.]


Think of other ways to invoke the ability of the model to reflect on your original ideas and help
you refine and improve them. Just do not start with the model's ideas, because it is you who
should take the lead in this task, and this is the role of verification.


# Verifying The Correctness of GenAI Output


You may wonder: The earlier code version that generated a Circle class using the more compact
prompt had getters and setters, and the version generated using the contextualized prompting
has getters only. Why is that?
While ChatGPT is powerful, it's not perfect. Explaining why this is the case means we need to
explain how the models work. To put this in simple terms: the models work similar to how we as
humans use language, so if we have some ambiguity in understanding meaning and expressing
what we mean, so will models.


- © Mervat Abuelkheir 2025




CSEN401 Computer Programming


Lab


Slim Abdelnadher
Ahmed Abdelfattah
Mervat Abuelkheir


Therefore, ALWAYS verify the output. In the Circle example, having getters and setters should be
the norm, so we need to refer to external knowledge. Here are things you can do to verify the
GenAI output:


- Test the Code: Run the generated code in your IDE to check for errors.

- Cross-Check Concepts: Compare explanations with trusted sources like textbooks or official documentation.

- Ask for Clarification: If something is unclear, ask ChatGPT to explain further. This is what I did for the Circle class. Try it yourself and ask: "Why are there no setters in the Circle class?"4 See if you agree with the explanation.

- Ask for references or online sources: If you think you need to read more about the topic or project you are investigating, ask ChatGPT for references or sources. IF it provides you with a list, check the list and verify it is available online. ChatGPT is known for manufacturing non- existing sources if it cannot support its information.


# Example:


# Prompt: "Explain multiple inheritance in Java."


Verification:


Action: Look up inheritance in your Java textbook or online to confirm the explanation5.


Code Example:


Prompt: "Write a Java method to calculate the factorial of a number."


Verification:


Action: Test the method with different inputs (e.g., 5, 0) to ensure it works correctly.


As long as you know how the concepts work, or have external sources, or in the case of code and
programming you have the ability to compile and test your code, do not take the GenAI output
for granted. If the output does indeed exhibit issues or problems, do we abandon the tool? GenAI
tools are very useful and save us a lot of time an effort, but we need to learn how to prompt
them in a smarter way. We now know how a good prompt structure looks like, and how we can
break a complex task into more modular subtasks. Let's learn one more skill: the ability to interact


4 You need to have followed the example or provided the code with no setters.
5 For many foundational concepts, ChatGPT would usually be correct. It has been trained on many books so it
can have a great memory about definitions and foundations. However, Always exercise doubt and cross-
check, especially if the concepts are advanced.


- © Mervat Abuelkheir 2025




CSEN401 Computer Programming


Lab


Slim Abdelnadher
Ahmed Abdelfattah


Mervat Abuelkheir


the GenAI tool and make it think with you about its output so that you can both be critical


with


of the output and correct the generated responses step by step until we get the desired output.


# Iterative and Chain-of-Thought (CoT) Prompting


Chain-of-thought (CoT) prompting involves asking GenAI tools such as ChatGPT to "think aloud"
or explain its reasoning step by step. This helps us understand the logic behind the intermediate
steps in the solution and ensures that the GenAI tool stays on track towards a correct response.
The most common prompt part used to trigger a CoT by the GenAI tool is to use the statement
at the end of the prompt:


# "Let's think about this step by step."


Combining subtasks with CoT prompting is a great way to help you think critically and
systematically about the task. Let's use a Supermarket Inventory System as an example to
illustrate how these two techniques can work together. We will break the task down step by step,
showing how you can use CoT prompting to guide ChatGPT through the subtasks.


Step 1: Define the Problem and Break It into Subtasks


# Prompt:


"I'm building a 'SupermarketInventorySystem' in Java. Help me break this project
into smaller subtasks."


# ChatGPT Response:


Sure! Here's how you can break it down:


1. Create a 'Product' class to represent items in the supermarket.

2. Create an 'Inventory' class to manage the list of products.

3. Add methods to the 'Inventory' class to add, remove, and search for products.

4. Implement a method to calculate the total value of the inventory.

5. Test the system by creating a 'Supermarket' class that uses the 'Inventory' class.


Step 2: Use CoT Prompting for Subtask 1 (Create the 'Product' Class)


# Prompt:


"Let's start with the 'Product' class. Explain step by step what attributes and methods it
should have, and why."


# ChatGPT Response:


Sure! Here's the thought process:


- © Mervat Abuelkheir 2025




Slim Abdelnadher
Ahmed Abdelfattah


Mervat Abuelkheir


CSEN401 Computer Programming


Lab


1. A 'Product' should have attributes like 'name', 'price', and 'quantity' because these


are essential details for any item in a supermarket.


2. You'll need a constructor to initialize these attributes when a 'Product' object is


created.


3. You should also add getter and setter methods to access and modify these attributes,


as they are private (encapsulation).


4. Finally, you might want a method like 'calculateTotalValue()' to calculate the


total value of the product (price * quantity).


Step 3: Implement Subtask 1 with CoT


# Student's Prompt:


"Write the 'Product' class in Java, explaining each part as you go."


# ChatGPT Response:


Sure! Here's the code with explanations:
public class Product {
// Step 1: Define attributes
private String name; // Stores the product name
private double price; // Stores the product price
private int quantity; // Stores the product quantity


// Step 2: Create a constructor to initialize attributes


public Product(String name, double price, int quantity) {


this.name = name;


this.price = price;


this.quantity = quantity;


}


quantity; }


// Step 3: Add getters and setters for encapsulation


public String getName() { return name; }


public void setName(String name) { this.name = name; }


public double getPrice() { return price; }


public void setPrice(double price) { this.price = price; }


public int getQuantity() { return quantity; }


public void setQuantity(int quantity) { this.quantity =


// Step 4: Add a method to calculate total value


public double calculateTotalValue() {


// Total value = price * quantity


return price * quantity;


}


- © Mervat Abuelkheir 2025




Slim Abdelnadher
Ahmed Abdelfattah


Mervat Abuelkheir


CSEN401 Computer Programming


Lab


}


Explanation: This class now represents a product in the supermarket. It has attributes, a
constructor, getters/setters, and a method to calculate the total value.


Step 4: Use CoT Prompting for Subtask 2 (Create the 'Inventory' Class)


# Prompt:


"Now, let's create the 'Inventory' class. Explain step by step how it should work and
why."


# ChatGPT Response:


Sure! Here's the thought process:


1. The 'Inventory' class should manage a list of 'Product' objects. You can use an


'ArrayList' for this.


1. You'll need methods to: - Add a product to the inventory. - Remove a product from the inventory. - Search for a product by name. - Calculate the total value of all products in the inventory.

2. These methods will help you manage the supermarket's stock effectively.


Step 5: Implement Subtask 2 with CoT


Prompt:


"Write the 'Inventory' class in Java, explaining each part as you go."


# ChatGPT Response:


Sure! Here's the code with explanations:


import java.util.ArrayList;


import java.util.List;


public class Inventory {


// Step 1: Define a list to store products


private List<Product> products;


// Step 2: Create a constructor to initialize the list


public Inventory() {


products = new ArrayList<>();


}


- © Mervat Abuelkheir 2025




Slim Abdelnadher
Ahmed Abdelfattah


Mervat Abuelkheir


# CSEN401 Computer Programming


Lab


// Step 3: Add a method to add a product


public void addProduct(Product product) {


products.add(product); // Add the product to the list


}


// Step 4: Add a method to remove a product by name


public void removeProduct(String name) {


products.removeIf(product ->


product.getName().equals(name)); // Remove if the name matches
}


// Step 5: Add a method to calculate the total inventory


value
public double calculateTotalInventoryValue() {
double totalValue = 0;
for (Product product : products) {
totalValue += product.calculateTotalValue(); // Sum up
the total value of all products
}
return totalValue;
}
}


Explanation: This class now manages the supermarket's inventory. It can add, remove,


and calculate the total value of products.


Step 6: Test the System with CoT


# Prompt:


"Show me how to test the `Inventory` class, explaining each step."


# ChatGPT Response:


Sure! Here's how you can test it:


public class Supermarket {


public static void main(String[] args) {


// Step 1: Create some products


Product apple = new Product("Apple", 0.50, 100);


Product banana = new Product("Banana", 0.30, 150);


// Step 2: Create an inventory


Inventory inventory = new Inventory();


- © Mervat Abuelkheir 2025




Slim Abdelnadher
Ahmed Abdelfattah


Mervat Abuelkheir


CSEN401 Computer Programming


Lab


// Step 3: Add products to the inventory


inventory.addProduct(apple);


inventory.addProduct(banana);


// Step 4: Calculate the total inventory value


double totalValue =


inventory.calculateTotalInventoryValue();
System.out.println("Total Inventory Value: $" +
totalValue);


// Step 5: Remove a product and recalculate


inventory.removeProduct("Apple");


totalValue = inventory.calculateTotalInventoryValue();


System.out.println("Total Inventory Value after removing


apples: $" + totalValue);
}
}


Explanation: This test class creates products, adds them to the inventory, calculates the
total value, and demonstrates removing a product.


In this approach:


1. Subtasks break the project into smaller, manageable tasks.

2. CoT Prompting ask ChatGPT to explain its reasoning step by step.

3. Iterative Development allows us to build and test each component one at a time.


By combining these techniques, students can learn how to think systematically, write better
prompts, and understand the logic behind their code.


# Finale: Prompting Tips for Code Generation


Here are some prompting tips for working with code - generation, debugging, refactoring, and
testing:


Ask for Best Practices


# Example:


"Write a Java class `Employee`
public getters/setters."


with encapsulation. Use best practices like private attributes and


- © Mervat Abuelkheir 2025




CSEN401 Computer Programming


Lab


Slim Abdelnadher
Ahmed Abdelfattah


Mervat Abuelkheir


Request Debugging Help


# Examples:


"Scan the following code for potential problems." [Include the code snippet.]
"I'm getting a `NullPointerException` in this code. Help me fix this error."
snippet.]


[Include the code


Generate Test Cases


# Example:


"Write unit tests for this `Calculator` class using JUnit."


Refactor Code


# Example:


"Refactor this code


to make it more readable and efficient." [Include the code snippet.]


Combine Concepts


# Example:


"Write a Java program that uses inheritance and polymorphism. Create a base class `Shape` and
subclasses `Circle` and `Rectangle`."


By following these guidelines, you'll be able to use ChatGPT effectively for your Java OOP project.
Remember, practice makes perfect, and this is an iterative process - experiment with different
prompts and refine them to get the best results!


References and Sources


1. OpenAI Prompt Engineering Guide

2. Reddit Thread on Prompt Engineering: [r/PromptEngineering]

3. A cool guide to ChatGPT Prompt Engineering: [r/coolguides]

4. Prompt Engineering 101 for Developers

5. Official Java Documentation: [Oracle Java Docs]

- © Mervat Abuelkheir 2025


