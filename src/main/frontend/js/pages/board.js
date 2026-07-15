import '../board/color-picker.js';
import {initBoardInfo} from '../board/board-info.js';
import {initColumns} from '../board/columns.js';
import {initTaskTypes} from '../board/task-types.js';
import {initMembers} from '../board/members.js';
import {initTasks} from '../board/tasks.js';

document.addEventListener('DOMContentLoaded', () => {
    const boardHeader = document.querySelector('.board-header');
    if (!boardHeader) return; // not on a board page

    const boardId = boardHeader.dataset.boardId;

    initBoardInfo(boardId);
    initColumns(boardId);
    initTaskTypes(boardId);
    initMembers(boardId);
    initTasks(boardId);
});
